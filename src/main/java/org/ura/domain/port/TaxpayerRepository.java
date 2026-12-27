package org.ura.domain.port;

import org.ura.domain.model.Taxpayer;

import java.util.Optional;

public interface TaxpayerRepository {

    void add(Taxpayer taxpayer);

    Optional<Taxpayer> findByEmail(String email);

    boolean existsByTin(String tin);
}
