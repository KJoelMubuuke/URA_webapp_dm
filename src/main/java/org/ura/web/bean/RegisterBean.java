package org.ura.web.bean;

import org.ura.infrastructure.Application;
import org.ura.domain.model.DomainException;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Named;

@Named
@RequestScoped
public class RegisterBean {

    private String tin;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String password;
    private String confirmPassword;

    public String register() {
        if (password == null || !password.equals(confirmPassword)) {
            Messages.error("Registration failed", new DomainException("Passwords do not match"));
            return null;
        }
        try {
            Application.get().accounts().register(tin, firstName, lastName, email, phone, password);
            return "/login.xhtml?faces-redirect=true&registered=true";
        } catch (Exception e) {
            Messages.error("Registration Failed", e);
            return null;
        }
    }

    public String getTin() { return tin; }
    public void setTin(String tin) { this.tin = tin; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getConfirmPassword() { return confirmPassword; }
    public void setConfirmPassword(String confirmPassword) { this.confirmPassword = confirmPassword; }
}
