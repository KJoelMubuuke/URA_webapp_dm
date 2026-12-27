package org.ura.infrastructure.cli;

import org.ura.domain.model.DomainException;
import org.ura.domain.model.Taxpayer;
import org.ura.infrastructure.Application;

/**
 * Creates a staff account from environment variables. The website only ever
 * creates taxpayers, so officers are added here. See the README.
 */
public final class CreateStaffUser {

    private CreateStaffUser() {
    }

    public static void main(String[] args) {
        try {
            Taxpayer staff = Application.get().accounts().createStaff(
                    required("STAFF_EMAIL"), required("STAFF_PASSWORD"),
                    Taxpayer.Role.valueOf(required("STAFF_ROLE")));
            System.out.println("Created " + staff.getRole() + " account for " + staff.getEmail());
        } catch (DomainException e) {
            System.err.println(e.getMessage());
        } finally {
            Application.shutdown();
        }
    }

    private static String required(String name) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Set the " + name + " environment variable");
        }
        return value;
    }
}
