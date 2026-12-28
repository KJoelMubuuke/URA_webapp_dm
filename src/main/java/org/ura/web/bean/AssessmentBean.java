package org.ura.web.bean;

import org.ura.infrastructure.Application;
import jakarta.annotation.PostConstruct;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import org.ura.domain.model.Tax;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

@Named
@ViewScoped
public class AssessmentBean implements Serializable {

    private List<Tax> pendingTaxes;
    private Tax selectedTax;
    private BigDecimal assessedAmount;
    private String rejectionReason;

    @Inject
    private SessionBean sessionBean;

    @PostConstruct
    public void init() {
        pendingTaxes = Application.get().taxes().withStatus(Tax.Status.DECLARED);
    }

    public void selectTax(Tax tax) {
        this.selectedTax = tax;
        this.assessedAmount = tax.getDeclaredAmount();
        this.rejectionReason = null;
    }

    public void assess() {
        try {
            Application.get().taxes().assess(idOf(selectedTax), sessionBean.getLoggedInUser(), assessedAmount);
            Messages.info("Assessed", "Tax record assessed successfully.");
            selectedTax = null;
            init();
        } catch (Exception e) {
            Messages.error("Error", e);
        }
    }

    public void reject() {
        try {
            Application.get().taxes().reject(idOf(selectedTax), sessionBean.getLoggedInUser(), rejectionReason);
            Messages.info("Rejected", "Declaration rejected.");
            selectedTax = null;
            init();
        } catch (Exception e) {
            Messages.error("Error", e);
        }
    }

    private static Long idOf(Tax tax) {
        return tax == null ? null : tax.getId();
    }

    public List<Tax> getPendingTaxes() { return pendingTaxes; }
    public Tax getSelectedTax() { return selectedTax; }
    public void setSelectedTax(Tax selectedTax) { this.selectedTax = selectedTax; }
    public BigDecimal getAssessedAmount() { return assessedAmount; }
    public void setAssessedAmount(BigDecimal assessedAmount) { this.assessedAmount = assessedAmount; }
    public String getRejectionReason() { return rejectionReason; }
    public void setRejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; }
}
