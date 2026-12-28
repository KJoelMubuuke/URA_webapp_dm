package org.ura.infrastructure;

import org.hibernate.cfg.Configuration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.ura.domain.model.*;

import java.math.BigDecimal;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.ura.domain.model.Payment.PaymentMethod.CASH;

/** The use cases wired to a real, in-memory database. */
class ApplicationTest {

    private Application app;
    private Taxpayer payer;
    private Taxpayer officer;
    private Taxpayer clearanceOfficer;

    @BeforeEach
    void setUp() {
        Configuration config = new Configuration().configure();
        config.setProperty("hibernate.connection.driver_class", "org.h2.Driver");
        config.setProperty("hibernate.connection.url", "jdbc:h2:mem:ura;DB_CLOSE_DELAY=-1");
        config.setProperty("hibernate.connection.username", "sa");
        config.setProperty("hibernate.connection.password", "");
        config.setProperty("hibernate.dialect", "org.hibernate.dialect.H2Dialect");
        config.setProperty("hibernate.hbm2ddl.auto", "create-drop");
        app = new Application(config.buildSessionFactory());

        payer = app.accounts().register("100", "Test", "Payer", "payer@example.com", "0700000000", "password-1");
        officer = app.accounts().createStaff("tax@example.com", "a-long-password", Taxpayer.Role.TAX_OFFICER);
        clearanceOfficer = app.accounts().createStaff("clear@example.com", "a-long-password", Taxpayer.Role.CLEARANCE_OFFICER);
    }

    @AfterEach
    void tearDown() {
        app.close();
    }

    private Long assessedTax() {
        Long id = app.taxes().declare(payer, Tax.TaxType.VAT, "2026-01", new BigDecimal("1000")).getId();
        app.taxes().assess(id, officer, new BigDecimal("1000"));
        return id;
    }

    private Tax reload(Long id) {
        return app.taxes().taxesOf(payer).stream().filter(t -> t.getId().equals(id)).findFirst().orElseThrow();
    }

    @Test
    void followsATaxFromDeclarationToCertificate() {
        Long id = assessedTax();
        assertEquals(1, app.taxes().payableTaxesOf(payer).size());

        app.taxes().pay(id, payer, new BigDecimal("1000"), CASH);
        assertEquals(Tax.Status.PAID, reload(id).getStatus());
        assertTrue(app.taxes().payableTaxesOf(payer).isEmpty());

        TaxClearance certificate = app.clearances().issue(id, clearanceOfficer);
        assertEquals(id, app.clearances().verify(certificate.getCertificateNumber()).getTax().getId());
        assertThrows(DomainException.class, () -> app.clearances().issue(id, clearanceOfficer));
    }

    @Test
    void aRefusedPaymentSavesNothing() {
        Long id = assessedTax();
        assertThrows(DomainException.class, () -> app.taxes().pay(id, payer, new BigDecimal("1001"), CASH));
        assertEquals(Tax.Status.ASSESSED, reload(id).getStatus());
        assertEquals(0, reload(id).getAmountPaid().signum());
    }

    @Test
    void simultaneousPaymentsCannotOverpay() throws Exception {
        Long id = assessedTax();
        ExecutorService pool = Executors.newFixedThreadPool(2);
        try {
            Callable<Boolean> pay = () -> {
                try {
                    app.taxes().pay(id, payer, new BigDecimal("700"), CASH);
                    return true;
                } catch (DomainException e) {
                    return false;
                }
            };
            int accepted = 0;
            for (Future<Boolean> result : pool.invokeAll(List.of(pay, pay))) {
                if (result.get()) accepted++;
            }
            assertEquals(1, accepted);
            assertEquals(0, new BigDecimal("700").compareTo(reload(id).getAmountPaid()));
        } finally {
            pool.shutdownNow();
        }
    }

    @Test
    void registrationRejectsDuplicatesAndShortPasswords() {
        assertThrows(DomainException.class, () -> app.accounts()
                .register("100", "Test", "Payer", "new@example.com", "0700000000", "password-1"));
        assertThrows(DomainException.class, () -> app.accounts()
                .register("101", "Test", "Payer", "payer@example.com", "0700000000", "password-1"));
        assertThrows(DomainException.class, () -> app.accounts()
                .register("102", "Test", "Payer", "short@example.com", "0700000000", "short"));
    }

    @Test
    void signInDoesNotRevealWhetherAnAccountExists() {
        assertEquals(payer.getId(), app.accounts().signIn("payer@example.com", "password-1").getId());
        String wrongPassword = assertThrows(DomainException.class,
                () -> app.accounts().signIn("payer@example.com", "wrong")).getMessage();
        String unknownEmail = assertThrows(DomainException.class,
                () -> app.accounts().signIn("nobody@example.com", "wrong")).getMessage();
        assertEquals(wrongPassword, unknownEmail);
    }
}
