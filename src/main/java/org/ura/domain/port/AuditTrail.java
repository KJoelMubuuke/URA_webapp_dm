package org.ura.domain.port;

import org.ura.domain.model.AuditLog;

public interface AuditTrail {

    void record(AuditLog entry);
}
