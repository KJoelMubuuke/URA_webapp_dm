package org.ura.application;

import org.ura.domain.model.AuditLog;
import org.ura.domain.model.DomainException;
import org.ura.domain.model.Taxpayer;
import org.ura.domain.port.AuditTrail;
import org.ura.domain.port.TaxpayerRepository;

/** Registration, sign-in and staff accounts. */
public class AccountService {

    private static final int MIN_PASSWORD = 8;
    private static final int MIN_STAFF_PASSWORD = 12;

    private final Transactions transactions;
    private final TaxpayerRepository taxpayers;
    private final AuditTrail audit;
    private final PasswordHasher hasher;

    public AccountService(Transactions transactions, TaxpayerRepository taxpayers,
                          AuditTrail audit, PasswordHasher hasher) {
        this.transactions = transactions;
        this.taxpayers = taxpayers;
        this.audit = audit;
        this.hasher = hasher;
    }

    public Taxpayer register(String tin, String firstName, String lastName,
                             String email, String phone, String password) {
        requireLength(password, MIN_PASSWORD);
        return transactions.run(() -> {
            if (taxpayers.existsByTin(tin)) {
                throw new DomainException("TIN already registered");
            }
            requireNewEmail(email);
            Taxpayer taxpayer = Taxpayer.register(tin, firstName, lastName, email, phone, hasher.hash(password));
            taxpayers.add(taxpayer);
            audit.record(new AuditLog("TAXPAYER_REGISTERED", "Taxpayer", taxpayer.getId(), taxpayer,
                    "New taxpayer registered: " + taxpayer.getTin()));
            return taxpayer;
        });
    }

    public Taxpayer createStaff(String email, String password, Taxpayer.Role role) {
        requireLength(password, MIN_STAFF_PASSWORD);
        return transactions.run(() -> {
            requireNewEmail(email);
            Taxpayer staff = Taxpayer.staff(email, hasher.hash(password), role);
            taxpayers.add(staff);
            audit.record(new AuditLog("STAFF_CREATED", "Taxpayer", staff.getId(), staff, "Created " + role));
            return staff;
        });
    }

    /**
     * The message is the same for an unknown email and a wrong password, so the
     * sign-in page cannot be used to find out who has an account.
     */
    public Taxpayer signIn(String email, String password) {
        Taxpayer taxpayer = transactions.run(() -> taxpayers.findByEmail(email).orElse(null));
        if (taxpayer == null || password == null || !hasher.matches(password, taxpayer.getPasswordHash())) {
            throw new DomainException("Invalid email or password");
        }
        if (!taxpayer.isActive()) {
            throw new DomainException("This account is not active. Contact support.");
        }
        return taxpayer;
    }

    private void requireNewEmail(String email) {
        if (taxpayers.findByEmail(email).isPresent()) {
            throw new DomainException("Email already registered");
        }
    }

    private static void requireLength(String password, int minimum) {
        if (password == null || password.length() < minimum) {
            throw new DomainException("Password must be at least " + minimum + " characters");
        }
    }
}
