package org.ura.domain.model;

import jakarta.persistence.*;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.UUID;

/** Proof that a tax record is fully paid. Valid for one year. */
@Entity
@Table(name = "tax_clearance")
public class TaxClearance implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "tax_id", nullable = false, unique = true)
    private Tax tax;

    @ManyToOne
    @JoinColumn(name = "issued_by", nullable = false)
    private Taxpayer issuedBy;

    @Column(nullable = false)
    private LocalDateTime issuedAt;

    @Column(unique = true, nullable = false)
    private String certificateNumber;

    @Column(nullable = false)
    private LocalDateTime validUntil;

    protected TaxClearance() {
        // required by Hibernate
    }

    public static TaxClearance issue(Tax tax, Taxpayer officer, LocalDateTime now) {
        if (officer == null || !officer.canIssueClearance()) {
            throw new DomainException("Only clearance officers can issue clearance certificates");
        }
        if (tax.getStatus() != Tax.Status.PAID) {
            throw new DomainException("Clearance needs a fully paid tax. Current status: " + tax.getStatus());
        }
        TaxClearance clearance = new TaxClearance();
        clearance.tax = tax;
        clearance.issuedBy = officer;
        clearance.issuedAt = now;
        clearance.validUntil = now.plusYears(1);
        clearance.certificateNumber = "URA-CLR-" + now.getYear() + "-"
                + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
        return clearance;
    }

    public boolean isExpired(LocalDateTime now) {
        return !now.isBefore(validUntil);
    }

    public Long getId() { return id; }
    public Tax getTax() { return tax; }
    public Taxpayer getIssuedBy() { return issuedBy; }
    public LocalDateTime getIssuedAt() { return issuedAt; }
    public String getCertificateNumber() { return certificateNumber; }
    public LocalDateTime getValidUntil() { return validUntil; }
}
