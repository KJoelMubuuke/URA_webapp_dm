package org.ura.infrastructure.persistence;

import org.hibernate.LockMode;
import org.ura.domain.model.Payment;
import org.ura.domain.model.Tax;
import org.ura.domain.port.TaxRepository;

import java.util.List;
import java.util.Optional;

public class HibernateTaxRepository implements TaxRepository {

    private final HibernateTransactions transactions;

    public HibernateTaxRepository(HibernateTransactions transactions) {
        this.transactions = transactions;
    }

    @Override
    public void add(Tax tax) {
        transactions.session().persist(tax);
    }

    @Override
    public void add(Payment payment) {
        transactions.session().persist(payment);
    }

    @Override
    public Optional<Tax> findForUpdate(Long id) {
        return Optional.ofNullable(transactions.session().get(Tax.class, id, LockMode.PESSIMISTIC_WRITE));
    }

    @Override
    public List<Tax> findByTaxpayer(Long taxpayerId) {
        return transactions.session()
                .createQuery("from Tax t where t.taxpayer.id = :id order by t.id desc", Tax.class)
                .setParameter("id", taxpayerId)
                .list();
    }

    @Override
    public List<Tax> findByStatus(Tax.Status status) {
        return transactions.session()
                .createQuery("from Tax t where t.status = :status order by t.id desc", Tax.class)
                .setParameter("status", status)
                .list();
    }
}
