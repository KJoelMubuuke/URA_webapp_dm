package org.ura.web.bean;

import org.ura.infrastructure.Application;
import org.ura.domain.model.DomainException;
import jakarta.annotation.PostConstruct;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import org.ura.domain.model.Payment;
import org.ura.domain.model.Tax;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;
import java.util.Collections;

@Named
@ViewScoped
public class PaymentBean implements Serializable {

    private List<Tax> payableTaxes;
    private Long selectedTaxId;
    private BigDecimal amount;
    private Payment.PaymentMethod method;

    @Inject
    private SessionBean sessionBean;

    @PostConstruct
    public void init() {
        if (!sessionBean.isTaxpayer()) {
            payableTaxes = Collections.emptyList();
            return;
        }
        payableTaxes = Application.get().taxes().payableTaxesOf(sessionBean.getLoggedInUser());
    }

    public String pay() {
        try {
            if (!sessionBean.isTaxpayer()) {
                throw new DomainException("Please sign in as a taxpayer before making a payment");
            }
            Application.get().taxes().pay(selectedTaxId, sessionBean.getLoggedInUser(), amount, method);
            return "/taxpayer/dashboard.xhtml?faces-redirect=true";
        } catch (Exception e) {
            Messages.error("Payment Failed", e);
            return null;
        }
    }

    public List<Payment.PaymentMethod> getPaymentMethods() { return List.of(Payment.PaymentMethod.values()); }
    public List<Tax> getPayableTaxes() { return payableTaxes; }
    public Long getSelectedTaxId() { return selectedTaxId; }
    public void setSelectedTaxId(Long selectedTaxId) { this.selectedTaxId = selectedTaxId; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public Payment.PaymentMethod getMethod() { return method; }
    public void setMethod(Payment.PaymentMethod method) { this.method = method; }
}
