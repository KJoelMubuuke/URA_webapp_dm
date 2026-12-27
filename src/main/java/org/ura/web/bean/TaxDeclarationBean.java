package org.ura.web.bean;

import org.ura.infrastructure.Application;
import org.ura.domain.model.DomainException;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import org.ura.domain.model.Tax;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

@Named
@ViewScoped
public class TaxDeclarationBean implements Serializable {

    private Tax.TaxType taxType;
    private String period;
    private BigDecimal declaredAmount;

    @Inject
    private SessionBean sessionBean;

    public String declare() {
        try {
            if (!sessionBean.isTaxpayer()) {
                throw new DomainException("Please sign in as a taxpayer before submitting a declaration");
            }
            Application.get().taxes().declare(sessionBean.getLoggedInUser(), taxType, period, declaredAmount);
            Messages.info("Submitted", "Tax declaration submitted for review.");
            return "/taxpayer/dashboard.xhtml?faces-redirect=true";
        } catch (Exception e) {
            Messages.error("Failed", e);
            return null;
        }
    }

    public List<Tax.TaxType> getTaxTypes() { return Arrays.asList(Tax.TaxType.values()); }

    public Tax.TaxType getTaxType() { return taxType; }
    public void setTaxType(Tax.TaxType taxType) { this.taxType = taxType; }
    public String getPeriod() { return period; }
    public void setPeriod(String period) { this.period = period; }
    public BigDecimal getDeclaredAmount() { return declaredAmount; }
    public void setDeclaredAmount(BigDecimal declaredAmount) { this.declaredAmount = declaredAmount; }
}
