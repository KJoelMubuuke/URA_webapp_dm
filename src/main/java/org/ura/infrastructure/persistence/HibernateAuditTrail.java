package org.ura.infrastructure.persistence;

import org.ura.domain.model.AuditLog;
import org.ura.domain.port.AuditTrail;

public class HibernateAuditTrail implements AuditTrail {

    private final HibernateTransactions transactions;

    public HibernateAuditTrail(HibernateTransactions transactions) {
        this.transactions = transactions;
    }

    @Override
    public void record(AuditLog entry) {
        transactions.session().persist(entry);
    }
}
