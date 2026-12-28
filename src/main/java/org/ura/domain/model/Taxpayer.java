package org.ura.domain.model;

import jakarta.persistence.*;

import java.io.Serializable;
import java.time.LocalDateTime;

/** Anyone who can sign in: a taxpayer or a member of staff, depending on role. */
@Entity
@Table(name = "taxpayer")
public class Taxpayer implements Serializable {

    private static final long serialVersionUID = 1L;

    public enum Role { TAXPAYER, TAX_OFFICER, CLEARANCE_OFFICER, ADMIN }

    public enum Status { ACTIVE, SUSPENDED, DEACTIVATED }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String tin;

    @Column(nullable = false)
    private String firstName;

    @Column(nullable = false)
    private String lastName;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(name = "Phone", nullable = false)
    private String phone;

    @Column(nullable = false)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    private Role role = Role.TAXPAYER;

    @Enumerated(EnumType.STRING)
    private Status status = Status.ACTIVE;

    private LocalDateTime createdAt = LocalDateTime.now();

    protected Taxpayer() {
        // required by Hibernate
    }

    private Taxpayer(String tin, String firstName, String lastName, String email,
                     String phone, String passwordHash, Role role) {
        this.tin = required(tin, "TIN");
        this.firstName = required(firstName, "First name");
        this.lastName = required(lastName, "Last name");
        this.email = required(email, "Email");
        this.phone = required(phone, "Phone");
        this.passwordHash = required(passwordHash, "Password");
        this.role = role;
    }

    public static Taxpayer register(String tin, String firstName, String lastName,
                                    String email, String phone, String passwordHash) {
        return new Taxpayer(tin, firstName, lastName, email, phone, passwordHash, Role.TAXPAYER);
    }

    public static Taxpayer staff(String email, String passwordHash, Role role) {
        if (role == null || role == Role.TAXPAYER) {
            throw new DomainException("Staff need a staff role");
        }
        return new Taxpayer("STAFF-" + email, "Staff", role.name(), email, "-", passwordHash, role);
    }

    public boolean canReviewDeclarations() {
        return role == Role.TAX_OFFICER || role == Role.ADMIN;
    }

    public boolean canIssueClearance() {
        return role == Role.CLEARANCE_OFFICER || role == Role.ADMIN;
    }

    public boolean isActive() {
        return status == Status.ACTIVE;
    }

    public boolean isSamePersonAs(Taxpayer other) {
        return this == other || (other != null && id != null && id.equals(other.getId()));
    }

    private static String required(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new DomainException(name + " is required");
        }
        return value.trim();
    }

    public Long getId() { return id; }
    public String getTin() { return tin; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getPasswordHash() { return passwordHash; }
    public Role getRole() { return role; }
    public Status getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
