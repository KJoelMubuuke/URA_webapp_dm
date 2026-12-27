package org.ura.domain.port;

import org.ura.domain.model.Payment;
import org.ura.domain.model.Tax;

import java.util.List;
import java.util.Optional;

public interface TaxRepository {

    void add(Tax tax);

    void add(Payment payment);

    /** Loads a tax record and locks it until the transaction ends. */
    Optional<Tax> findForUpdate(Long id);

    List<Tax> findByTaxpayer(Long taxpayerId);

    List<Tax> findByStatus(Tax.Status status);
}
