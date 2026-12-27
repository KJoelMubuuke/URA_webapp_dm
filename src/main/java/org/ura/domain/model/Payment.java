package org.ura.domain.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/** A recorded payment. Created only by {@link Tax#pay}, and never changed. */
@Entity
@Table(name = "payment")
public class Payment {

    public enum PaymentMethod { MOBILE_MONEY, BANK_TRANSFER, CASH }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "tax_id", nullable = false)
    private Tax tax;

    @Column(nullable = false)
    private BigDecimal amount;

    @Column(unique = true, nullable = false)
    private String paymentReference;

    @Column(nullable = false)
    private LocalDateTime paymentDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentMethod method;

    @Column(unique = true)
    private String receiptNumber;

    protected Payment() {
        // required by Hibernate
    }

    Payment(Tax tax, BigDecimal amount, PaymentMethod method) {
        this.tax = tax;
        this.amount = amount;
        this.method = method;
        this.paymentReference = "PAY-" + UUID.randomUUID();
        this.receiptNumber = "RCP-" + UUID.randomUUID();
        this.paymentDate = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public Tax getTax() { return tax; }
    public BigDecimal getAmount() { return amount; }
    public String getPaymentReference() { return paymentReference; }
    public LocalDateTime getPaymentDate() { return paymentDate; }
    public PaymentMethod getMethod() { return method; }
    public String getReceiptNumber() { return receiptNumber; }
}
