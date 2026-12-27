package org.ura.domain.model;

import jakarta.persistence.*;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * A tax record and the rules for moving it through its life:
 * DECLARED, then ASSESSED or REJECTED, then PARTIALLY_PAID and PAID.
 *
 * There are no setters for these fields, so the rules cannot be bypassed.
 */
@Entity
@Table(name = "tax")
public class Tax implements Serializable {

    private static final long serialVersionUID = 1L;

    public enum TaxType { INCOME_TAX, VAT, RENTAL_TAX }

    public enum Status { DRAFT, DECLARED, ASSESSED, REJECTED, PARTIALLY_PAID, PAID }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "taxpayer_id", nullable = false)
    private Taxpayer taxpayer;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TaxType taxType;

    @Column(nullable = false)
    private String period;

    @Column(nullable = false)
    private BigDecimal declaredAmount;

    private BigDecimal assessedAmount;

    private BigDecimal amountPaid = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status = Status.DRAFT;

    @ManyToOne
    @JoinColumn(name = "reviewed_by")
    private Taxpayer reviewedBy;

    private String rejectionReason;

    protected Tax() {
        // required by Hibernate
    }

    public static Tax declare(Taxpayer taxpayer, TaxType taxType, String period, BigDecimal declaredAmount) {
        if (taxpayer == null || taxpayer.getRole() != Taxpayer.Role.TAXPAYER) {
            throw new DomainException("Only taxpayers can declare tax");
        }
        if (taxType == null) {
            throw new DomainException("Tax type is required");
        }
        if (period == null || period.isBlank()) {
            throw new DomainException("Period is required");
        }
        requirePositive(declaredAmount, "Declared amount");

        Tax tax = new Tax();
        tax.taxpayer = taxpayer;
        tax.taxType = taxType;
        tax.period = period.trim();
        tax.declaredAmount = declaredAmount;
        tax.status = Status.DECLARED;
        return tax;
    }

    public void assess(Taxpayer officer, BigDecimal amount) {
        requireReviewable(officer);
        requirePositive(amount, "Assessed amount");
        this.assessedAmount = amount;
        this.reviewedBy = officer;
        this.status = Status.ASSESSED;
    }

    public void reject(Taxpayer officer, String reason) {
        requireReviewable(officer);
        if (reason == null || reason.isBlank()) {
            throw new DomainException("Rejection reason is required");
        }
        this.rejectionReason = reason.trim();
        this.reviewedBy = officer;
        this.status = Status.REJECTED;
    }

    /** Applies a full or partial payment and returns the payment record. */
    public Payment pay(Taxpayer payer, BigDecimal amount, Payment.PaymentMethod method) {
        if (payer == null || !taxpayer.isSamePersonAs(payer)) {
            throw new DomainException("You can only pay your own taxes");
        }
        requirePositive(amount, "Payment amount");
        if (method == null) {
            throw new DomainException("Payment method is required");
        }
        if (status == Status.PAID) {
            throw new DomainException("This tax is already fully paid");
        }
        if (!isPayable()) {
            throw new DomainException("This tax must be assessed before it can be paid");
        }
        if (amount.compareTo(getOutstandingAmount()) > 0) {
            throw new DomainException("Payment is more than the outstanding balance of " + getOutstandingAmount());
        }

        amountPaid = amountPaid.add(amount);
        status = getOutstandingAmount().signum() == 0 ? Status.PAID : Status.PARTIALLY_PAID;
        return new Payment(this, amount, method);
    }

    public boolean isPayable() {
        return status == Status.ASSESSED || status == Status.PARTIALLY_PAID;
    }

    public BigDecimal getOutstandingAmount() {
        return assessedAmount == null ? BigDecimal.ZERO : assessedAmount.subtract(amountPaid);
    }

    private void requireReviewable(Taxpayer officer) {
        if (officer == null || !officer.canReviewDeclarations()) {
            throw new DomainException("Only tax officers can review declarations");
        }
        if (status != Status.DECLARED) {
            throw new DomainException("Only declared taxes can be reviewed. Current status: " + status);
        }
    }

    private static void requirePositive(BigDecimal amount, String name) {
        if (amount == null || amount.signum() <= 0) {
            throw new DomainException(name + " must be positive");
        }
    }

    public Long getId() { return id; }
    public Taxpayer getTaxpayer() { return taxpayer; }
    public TaxType getTaxType() { return taxType; }
    public String getPeriod() { return period; }
    public BigDecimal getDeclaredAmount() { return declaredAmount; }
    public BigDecimal getAssessedAmount() { return assessedAmount; }
    public BigDecimal getAmountPaid() { return amountPaid; }
    public Status getStatus() { return status; }
    public Taxpayer getReviewedBy() { return reviewedBy; }
    public String getRejectionReason() { return rejectionReason; }
}
