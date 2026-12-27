package org.ura.infrastructure.persistence;

import org.ura.domain.model.TaxClearance;
import org.ura.domain.port.ClearanceRepository;

import java.util.Optional;

public class HibernateClearanceRepository implements ClearanceRepository {

    private final HibernateTransactions transactions;

    public HibernateClearanceRepository(HibernateTransactions transactions) {
        this.transactions = transactions;
    }

    @Override
    public void add(TaxClearance clearance) {
        transactions.session().persist(clearance);
    }

    @Override
    public boolean existsForTax(Long taxId) {
        return transactions.session()
                .createQuery("select count(c) from TaxClearance c where c.tax.id = :id", Long.class)
                .setParameter("id", taxId)
                .uniqueResult() > 0;
    }

    @Override
    public Optional<TaxClearance> findByCertificateNumber(String number) {
        return transactions.session()
                .createQuery("from TaxClearance c where c.certificateNumber = :number", TaxClearance.class)
                .setParameter("number", number)
                .uniqueResultOptional();
    }
}
