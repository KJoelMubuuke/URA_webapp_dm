package org.ura.domain.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/** Who did what, and when. Append-only. */
@Entity
@Table(name = "audit_log")
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String action;

    @Column(nullable = false)
    private String entityType;

    private Long entityId;

    @ManyToOne
    @JoinColumn(name = "performed_by")
    private Taxpayer performedBy;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false)
    private LocalDateTime timestamp = LocalDateTime.now();

    protected AuditLog() {
        // required by Hibernate
    }

    public AuditLog(String action, String entityType, Long entityId, Taxpayer performedBy, String description) {
        this.action = action;
        this.entityType = entityType;
        this.entityId = entityId;
        this.performedBy = performedBy;
        this.description = description;
    }

    public Long getId() { return id; }
    public String getAction() { return action; }
    public String getEntityType() { return entityType; }
    public Long getEntityId() { return entityId; }
    public Taxpayer getPerformedBy() { return performedBy; }
    public String getDescription() { return description; }
    public LocalDateTime getTimestamp() { return timestamp; }
}
