package org.ura.web.bean;

import org.ura.infrastructure.Application;
import jakarta.annotation.PostConstruct;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import org.ura.domain.model.Tax;

import java.io.Serializable;
import java.util.List;

@Named
@ViewScoped
public class TaxpayerDashboardBean implements Serializable {

    private List<Tax> myTaxes;

    @Inject
    private SessionBean sessionBean;

    @PostConstruct
    public void init() {
        if (!sessionBean.isTaxpayer()) {
            myTaxes = List.of();
            return;
        }
        myTaxes = Application.get().taxes().taxesOf(sessionBean.getLoggedInUser());
    }

    public List<Tax> getMyTaxes() { return myTaxes; }
}
