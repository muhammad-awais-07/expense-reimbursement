package org.enterprise.expensereimbursement.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.enterprise.expensereimbursement.dto.payload.AuditPayload;
import org.hibernate.Hibernate;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.util.List;

/**
 * Entity for "audit_logs" table to audit system logs
 * @author muhammad-awais
 * */

@NoArgsConstructor
@Getter
@Entity
@Table(name = "audit_logs")
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Setter
    @NotBlank
    @Column(name = "action_name", nullable = false, length = 100)
    private String actionName;

    @Setter
    @NotBlank
    @Column(name = "performed_by", nullable = false, length = 100)
    private String performedBy;

    @NotBlank
    @Setter
    @Column(name = "target_entity", nullable = false, length = 100)
    private String targetEntity;

    @Setter
    @Column(name = "target_entity_id")
    private Long targetEntityId;

    @Setter
    @NotNull
    @Column(name = "execution_time_ms", nullable = false)
    private Long executionTimeMs;

    @NotNull
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Setter
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "details", columnDefinition = "jsonb", updatable = false)
    private AuditPayload details;

    @PrePersist
    protected void onCreate(){this.createdAt = Instant.now();}

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null || Hibernate.getClass(this) != Hibernate.getClass(obj))
            return false;

        AuditLog auditLog = (AuditLog) obj;
        return this.id != null && this.id.equals(auditLog.getId());
    }

    @Override
    public int hashCode(){
      return Hibernate.getClass(this).hashCode();
    }
}
