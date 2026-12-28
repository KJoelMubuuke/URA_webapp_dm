package org.ura.domain.model;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.ura.domain.model.Payment.PaymentMethod.CASH;

/** The business rules on their own: no database, no framework, no mocks. */
class TaxTest {

    private final Taxpayer payer = Taxpayer.register("100", "Test", "Payer", "p@example.com", "0700000000", "hash");
    private final Taxpayer stranger = Taxpayer.register("200", "Other", "Payer", "o@example.com", "0700000001", "hash");
    private final Taxpayer officer = Taxpayer.staff("t@example.com", "hash", Taxpayer.Role.TAX_OFFICER);
    private final Taxpayer clearanceOfficer = Taxpayer.staff("c@example.com", "hash", Taxpayer.Role.CLEARANCE_OFFICER);

    private static BigDecimal ugx(String amount) {
        return new BigDecimal(amount);
    }

    private Tax declared() {
        return Tax.declare(payer, Tax.TaxType.VAT, "2026-01", ugx("1000"));
    }

    private Tax assessed() {
        Tax tax = declared();
        tax.assess(officer, ugx("1000"));
        return tax;
    }

    @Test
    void declarationNeedsATaxpayerAPeriodAndAPositiveAmount() {
        assertEquals(Tax.Status.DECLARED, declared().getStatus());
        assertThrows(DomainException.class, () -> Tax.declare(officer, Tax.TaxType.VAT, "2026-01", ugx("1")));
        assertThrows(DomainException.class, () -> Tax.declare(payer, Tax.TaxType.VAT, " ", ugx("1")));
        assertThrows(DomainException.class, () -> Tax.declare(payer, Tax.TaxType.VAT, "2026-01", ugx("0")));
    }

    @Test
    void onlyATaxOfficerCanReview() {
        assertThrows(DomainException.class, () -> declared().assess(payer, ugx("10")));
        assertThrows(DomainException.class, () -> declared().reject(clearanceOfficer, "No"));
    }

    @Test
    void aRejectionNeedsAReasonAndIsFinal() {
        Tax tax = declared();
        assertThrows(DomainException.class, () -> tax.reject(officer, ""));
        tax.reject(officer, "Missing documents");
        assertEquals(Tax.Status.REJECTED, tax.getStatus());
        assertThrows(DomainException.class, () -> tax.assess(officer, ugx("10")));
    }

    @Test
    void cannotBePaidBeforeAssessment() {
        assertThrows(DomainException.class, () -> declared().pay(payer, ugx("10"), CASH));
    }

    @Test
    void partPaymentsAddUpToPaid() {
        Tax tax = assessed();
        tax.pay(payer, ugx("400"), CASH);
        assertEquals(Tax.Status.PARTIALLY_PAID, tax.getStatus());
        assertEquals(ugx("600"), tax.getOutstandingAmount());

        tax.pay(payer, ugx("600.00"), CASH);
        assertEquals(Tax.Status.PAID, tax.getStatus());
        assertThrows(DomainException.class, () -> tax.pay(payer, ugx("1"), CASH));
    }

    @Test
    void rejectsOverpaymentAndPaymentsBySomeoneElse() {
        Tax tax = assessed();
        assertThrows(DomainException.class, () -> tax.pay(payer, ugx("1000.01"), CASH));
        assertThrows(DomainException.class, () -> tax.pay(stranger, ugx("10"), CASH));
        assertEquals(BigDecimal.ZERO, tax.getAmountPaid());
    }

    @Test
    void clearanceNeedsFullPaymentAndExpiresAfterAYear() {
        LocalDateTime now = LocalDateTime.of(2026, 1, 1, 9, 0);
        Tax tax = assessed();
        assertThrows(DomainException.class, () -> TaxClearance.issue(tax, clearanceOfficer, now));

        tax.pay(payer, ugx("1000"), CASH);
        assertThrows(DomainException.class, () -> TaxClearance.issue(tax, payer, now));

        TaxClearance clearance = TaxClearance.issue(tax, clearanceOfficer, now);
        assertFalse(clearance.isExpired(now.plusYears(1).minusSeconds(1)));
        assertTrue(clearance.isExpired(now.plusYears(1)));
    }
}
