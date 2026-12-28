package org.ura.application;

import org.ura.domain.model.AuditLog;
import org.ura.domain.model.DomainException;
import org.ura.domain.model.Tax;
import org.ura.domain.model.TaxClearance;
import org.ura.domain.model.Taxpayer;
import org.ura.domain.port.AuditTrail;
import org.ura.domain.port.ClearanceRepository;
import org.ura.domain.port.TaxRepository;

import java.time.Clock;
import java.time.LocalDateTime;

/** Issuing and verifying tax clearance certificates. */
public class ClearanceService {

    private final Transactions transactions;
    private final TaxRepository taxes;
    private final ClearanceRepository clearances;
    private final AuditTrail audit;
    private final Clock clock;

    public ClearanceService(Transactions transactions, TaxRepository taxes,
                            ClearanceRepository clearances, AuditTrail audit, Clock clock) {
        this.transactions = transactions;
        this.taxes = taxes;
        this.clearances = clearances;
        this.audit = audit;
        this.clock = clock;
    }

    public TaxClearance issue(Long taxId, Taxpayer officer) {
        if (taxId == null) {
            throw new DomainException("Select a tax record first");
        }
        return transactions.run(() -> {
            Tax tax = taxes.findForUpdate(taxId).orElseThrow(() -> new DomainException("Tax record not found"));
            TaxClearance clearance = TaxClearance.issue(tax, officer, LocalDateTime.now(clock));
            if (clearances.existsForTax(taxId)) {
                throw new DomainException("A certificate was already issued for this tax record");
            }
            clearances.add(clearance);
            audit.record(new AuditLog("CLEARANCE_ISSUED", "TaxClearance", clearance.getId(), officer,
                    "Certificate " + clearance.getCertificateNumber()));
            return clearance;
        });
    }

    public TaxClearance verify(String certificateNumber) {
        TaxClearance clearance = transactions.run(() ->
                clearances.findByCertificateNumber(certificateNumber).orElse(null));
        if (clearance == null) {
            throw new DomainException("Certificate not found");
        }
        if (clearance.isExpired(LocalDateTime.now(clock))) {
            throw new DomainException("Certificate expired on " + clearance.getValidUntil().toLocalDate());
        }
        return clearance;
    }
}
