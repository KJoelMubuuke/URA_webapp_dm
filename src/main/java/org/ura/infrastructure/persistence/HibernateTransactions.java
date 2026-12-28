package org.ura.infrastructure.persistence;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.ura.application.Transactions;

import java.util.function.Supplier;

/** Opens one session per use case and shares it with the repositories. */
public class HibernateTransactions implements Transactions {

    private final SessionFactory sessionFactory;
    private final ThreadLocal<Session> current = new ThreadLocal<>();

    public HibernateTransactions(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    @Override
    public <T> T run(Supplier<T> work) {
        if (current.get() != null) {
            return work.get(); // already inside a transaction: join it
        }
        try (Session session = sessionFactory.openSession()) {
            current.set(session);
            Transaction transaction = session.beginTransaction();
            try {
                T result = work.get();
                transaction.commit();
                return result;
            } catch (RuntimeException e) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw e;
            }
        } finally {
            current.remove();
        }
    }

    Session session() {
        Session session = current.get();
        if (session == null) {
            throw new IllegalStateException("Repositories must be used inside a transaction");
        }
        return session;
    }
}
