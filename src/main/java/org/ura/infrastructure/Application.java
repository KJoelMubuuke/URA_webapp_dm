package org.ura.infrastructure;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import org.ura.application.AccountService;
import org.ura.application.ClearanceService;
import org.ura.application.TaxService;
import org.ura.infrastructure.persistence.*;
import org.ura.infrastructure.security.BcryptPasswordHasher;

import java.time.Clock;

/**
 * Composition root: the one place where services are connected to their
 * database implementations.
 */
public final class Application implements AutoCloseable {

    private static volatile Application instance;

    private final SessionFactory sessionFactory;
    private final AccountService accounts;
    private final TaxService taxes;
    private final ClearanceService clearances;

    public Application(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
        var transactions = new HibernateTransactions(sessionFactory);
        var taxRepository = new HibernateTaxRepository(transactions);
        var audit = new HibernateAuditTrail(transactions);
        this.accounts = new AccountService(transactions, new HibernateTaxpayerRepository(transactions),
                audit, new BcryptPasswordHasher());
        this.taxes = new TaxService(transactions, taxRepository, audit);
        this.clearances = new ClearanceService(transactions, taxRepository,
                new HibernateClearanceRepository(transactions), audit, Clock.systemDefaultZone());
    }

    /** Created on first use, so the site can start before the database does. */
    public static Application get() {
        if (instance == null) {
            synchronized (Application.class) {
                if (instance == null) {
                    instance = new Application(configurationFromEnvironment().buildSessionFactory());
                }
            }
        }
        return instance;
    }

    public static synchronized void shutdown() {
        if (instance != null) {
            instance.close();
            instance = null;
        }
    }

    /** Credentials come from the environment, so none are committed. */
    private static Configuration configurationFromEnvironment() {
        Configuration configuration = new Configuration().configure();
        override(configuration, "hibernate.connection.url", "DB_URL");
        override(configuration, "hibernate.connection.username", "DB_USER");
        override(configuration, "hibernate.connection.password", "DB_PASSWORD");
        return configuration;
    }

    private static void override(Configuration configuration, String property, String variable) {
        String value = System.getenv(variable);
        if (value != null && !value.isBlank()) {
            configuration.setProperty(property, value);
        }
    }

    public AccountService accounts() { return accounts; }
    public TaxService taxes() { return taxes; }
    public ClearanceService clearances() { return clearances; }

    @Override
    public void close() {
        sessionFactory.close();
    }
}
