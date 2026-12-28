package org.ura.infrastructure.persistence;

import org.ura.domain.model.Taxpayer;
import org.ura.domain.port.TaxpayerRepository;

import java.util.Optional;

public class HibernateTaxpayerRepository implements TaxpayerRepository {

    private final HibernateTransactions transactions;

    public HibernateTaxpayerRepository(HibernateTransactions transactions) {
        this.transactions = transactions;
    }

    @Override
    public void add(Taxpayer taxpayer) {
        transactions.session().persist(taxpayer);
    }

    @Override
    public Optional<Taxpayer> findByEmail(String email) {
        return transactions.session()
                .createQuery("from Taxpayer t where t.email = :email", Taxpayer.class)
                .setParameter("email", email == null ? null : email.trim())
                .uniqueResultOptional();
    }

    @Override
    public boolean existsByTin(String tin) {
        return transactions.session()
                .createQuery("select count(t) from Taxpayer t where t.tin = :tin", Long.class)
                .setParameter("tin", tin == null ? null : tin.trim())
                .uniqueResult() > 0;
    }
}
