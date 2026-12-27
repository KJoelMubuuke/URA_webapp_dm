package org.ura.web.bean;

import org.ura.infrastructure.Application;
import jakarta.annotation.PostConstruct;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import org.ura.domain.model.Tax;
import org.ura.domain.model.TaxClearance;

import java.io.Serializable;
import java.util.List;

@Named
@ViewScoped
public class ClearanceBean implements Serializable {

    private List<Tax> paidTaxes;
    private Tax selectedTax;
    private TaxClearance issuedClearance;
    private String certNumberToVerify;
    private TaxClearance verifiedClearance;

    @Inject
    private SessionBean sessionBean;

    @PostConstruct
    public void init() {
        paidTaxes = Application.get().taxes().withStatus(Tax.Status.PAID);
    }

    public void selectTax(Tax tax) {
        this.selectedTax = tax;
        this.issuedClearance = null;
    }

    public void issueClearance() {
        try {
            issuedClearance = Application.get().clearances().issue(selectedTax == null ? null : selectedTax.getId(), sessionBean.getLoggedInUser());
            Messages.info("Issued", "Certificate: " + issuedClearance.getCertificateNumber());
            init();
        } catch (Exception e) {
            Messages.error("Error", e);
        }
    }

    public void verifyCertificate() {
        try {
            verifiedClearance = Application.get().clearances().verify(certNumberToVerify);
        } catch (Exception e) {
            verifiedClearance = null;
            Messages.error("Invalid", e);
        }
    }

    public List<Tax> getPaidTaxes() { return paidTaxes; }
    public Tax getSelectedTax() { return selectedTax; }
    public void setSelectedTax(Tax selectedTax) { this.selectedTax = selectedTax; }
    public TaxClearance getIssuedClearance() { return issuedClearance; }
    public String getCertNumberToVerify() { return certNumberToVerify; }
    public void setCertNumberToVerify(String certNumberToVerify) { this.certNumberToVerify = certNumberToVerify; }
    public TaxClearance getVerifiedClearance() { return verifiedClearance; }
}
