package org.ura.web.bean;

import org.ura.infrastructure.Application;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import org.ura.domain.model.Taxpayer;

@Named
@RequestScoped
public class LoginBean {

    private String email;
    private String password;

    @Inject
    private SessionBean sessionBean;

    public String login() {
        try {
            Taxpayer taxpayer = Application.get().accounts().signIn(email, password);
            // A new session id on sign-in prevents session fixation.
            FacesContext.getCurrentInstance().getExternalContext().getSession(true);
            ((HttpServletRequest) FacesContext.getCurrentInstance().getExternalContext().getRequest()).changeSessionId();
            sessionBean.setLoggedInUser(taxpayer);
            return switch (taxpayer.getRole()) {
                case TAXPAYER        -> "/taxpayer/dashboard.xhtml?faces-redirect=true";
                case TAX_OFFICER     -> "/officer/dashboard.xhtml?faces-redirect=true";
                case CLEARANCE_OFFICER -> "/clearance/dashboard.xhtml?faces-redirect=true";
                case ADMIN           -> "/officer/dashboard.xhtml?faces-redirect=true";
            };
        } catch (Exception e) {
            Messages.error("Login Failed", e);
            return null;
        }
    }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
