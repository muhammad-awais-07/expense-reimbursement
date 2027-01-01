package org.enterprise.expensereimbursement.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.enterprise.expensereimbursement.constant.ApprovalAction;
import org.hibernate.Hibernate;
import org.hibernate.annotations.JdbcType;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.dialect.type.PostgreSQLEnumJdbcType;
import org.hibernate.type.SqlTypes;

import java.time.OffsetDateTime;

/**
 * Entity for "approval_records" table
 * @author muhammad-awais
 * */

@NoArgsConstructor
@Getter
@Table(name = "approval_records")
@Entity
public class ApprovalRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @Setter
    @Enumerated(EnumType.STRING)
    @JdbcType(PostgreSQLEnumJdbcType.class)
    @Column(name = "action", columnDefinition = "approval_action", nullable = false)
    private ApprovalAction action;

    @JdbcTypeCode(SqlTypes.LONGVARCHAR)
    @Column(name = "comments", columnDefinition = "text")
    private String comments;

    @NotNull
    @Column(name = "action_timestamp",  nullable = false, updatable = false)
    private OffsetDateTime actionTimestamp;

    @NotNull
    @Setter
    @JsonBackReference("claim-records")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "claim_id", referencedColumnName = "id", nullable = false)
    private ExpenseClaim claim;

    @Setter
    @JsonBackReference("claim-employee")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approver_id", referencedColumnName = "id")
    private Employee approver;

    @PrePersist
    public void onCreate(){
        this.actionTimestamp =  OffsetDateTime.now();
    }

    @Override
    public boolean equals(Object obj){
        if (this == obj) return true;
        if (obj == null || Hibernate.getClass(this) != Hibernate.getClass(obj)) return false;
        ApprovalRecord rec = (ApprovalRecord) obj;
        return id != null && id.equals(rec.getId());
    }

    @Override
    public int hashCode() {
        return Hibernate.getClass(this).hashCode();
    }
}
