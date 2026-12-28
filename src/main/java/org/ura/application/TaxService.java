package org.ura.application;

import org.ura.domain.model.AuditLog;
import org.ura.domain.model.DomainException;
import org.ura.domain.model.Payment;
import org.ura.domain.model.Tax;
import org.ura.domain.model.Taxpayer;
import org.ura.domain.port.AuditTrail;
import org.ura.domain.port.TaxRepository;

import java.math.BigDecimal;
import java.util.List;

/**
 * Declaring, reviewing and paying tax. Each change re-reads the record under a
 * lock, so the rules are always checked against the latest data.
 */
public class TaxService {

    private final Transactions transactions;
    private final TaxRepository taxes;
    private final AuditTrail audit;

    public TaxService(Transactions transactions, TaxRepository taxes, AuditTrail audit) {
        this.transactions = transactions;
        this.taxes = taxes;
        this.audit = audit;
    }

    public Tax declare(Taxpayer taxpayer, Tax.TaxType type, String period, BigDecimal amount) {
        return transactions.run(() -> {
            Tax tax = Tax.declare(taxpayer, type, period, amount);
            taxes.add(tax);
            audit.record(new AuditLog("TAX_DECLARED", "Tax", tax.getId(), taxpayer, "Declared " + amount));
            return tax;
        });
    }

    public Tax assess(Long taxId, Taxpayer officer, BigDecimal amount) {
        return transactions.run(() -> {
            Tax tax = load(taxId);
            tax.assess(officer, amount);
            audit.record(new AuditLog("TAX_ASSESSED", "Tax", taxId, officer, "Assessed at " + amount));
            return tax;
        });
    }

    public Tax reject(Long taxId, Taxpayer officer, String reason) {
        return transactions.run(() -> {
            Tax tax = load(taxId);
            tax.reject(officer, reason);
            audit.record(new AuditLog("TAX_REJECTED", "Tax", taxId, officer, "Rejected: " + reason));
            return tax;
        });
    }

    public Payment pay(Long taxId, Taxpayer payer, BigDecimal amount, Payment.PaymentMethod method) {
        return transactions.run(() -> {
            Payment payment = load(taxId).pay(payer, amount, method);
            taxes.add(payment);
            audit.record(new AuditLog("PAYMENT_PROCESSED", "Payment", payment.getId(), payer,
                    "Paid " + amount + " via " + method + ". Receipt: " + payment.getReceiptNumber()));
            return payment;
        });
    }

    public List<Tax> taxesOf(Taxpayer taxpayer) {
        return transactions.run(() -> taxes.findByTaxpayer(taxpayer.getId()));
    }

    public List<Tax> payableTaxesOf(Taxpayer taxpayer) {
        return taxesOf(taxpayer).stream().filter(Tax::isPayable).toList();
    }

    public List<Tax> withStatus(Tax.Status status) {
        return transactions.run(() -> taxes.findByStatus(status));
    }

    private Tax load(Long taxId) {
        if (taxId == null) {
            throw new DomainException("Select a tax record first");
        }
        return taxes.findForUpdate(taxId).orElseThrow(() -> new DomainException("Tax record not found"));
    }
}
