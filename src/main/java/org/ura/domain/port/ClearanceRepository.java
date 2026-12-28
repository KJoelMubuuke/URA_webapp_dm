package org.ura.domain.port;

import org.ura.domain.model.TaxClearance;

import java.util.Optional;

public interface ClearanceRepository {

    void add(TaxClearance clearance);

    boolean existsForTax(Long taxId);

    Optional<TaxClearance> findByCertificateNumber(String certificateNumber);
}
