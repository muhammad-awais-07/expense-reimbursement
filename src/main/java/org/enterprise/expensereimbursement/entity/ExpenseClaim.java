package org.enterprise.expensereimbursement.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.enterprise.expensereimbursement.constant.ClaimStatus;
import org.hibernate.Hibernate;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.hibernate.annotations.JdbcType;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.dialect.type.PostgreSQLEnumJdbcType;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Entity for "expense_claims" table
 * @author muhammad-awais
 * */

@NoArgsConstructor
@Getter
@Table(name = "expense_claims",
indexes = {
        @Index(name = "idx_claims_employee_id", columnList = "employee_id"),
        @Index(name = "idx_claims_status", columnList = "status"),
        @Index(name = "idx_claims_dept_status", columnList = "department_id, status")
})
@Entity
public class ExpenseClaim {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Setter
    @Column(name = "claim_number", unique = true,  nullable = false, length = 50)
    private String claimNumber;

    @NotBlank
    @Setter
    @Column(name = "title", nullable = false, length = 150)
    private String title;

    @NotNull
    @Setter
    @Digits(integer = 13, fraction = 2)
    @DecimalMin(value = "0.00", message = "total amount cannot be negative")
    @Column(name = "total_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal totalAmount;

    @Setter
    @JdbcTypeCode(SqlTypes.LONGVARCHAR)
    @Column(name = "description", columnDefinition = "text")
    private String description;

    @NotNull
    @Setter
    @Enumerated(EnumType.STRING)
    @JdbcType(PostgreSQLEnumJdbcType.class)
    @Column(name = "status", columnDefinition = "claim_status", nullable = false)
    private ClaimStatus status;

    @Setter
    @Column(name = "submitted_at")
    private OffsetDateTime submittedAt;

    @NotNull
    @Setter
    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    @NotNull
    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @Valid
    @Setter
    @JsonBackReference("department-expenseClaims")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id", referencedColumnName = "id", nullable = false)
    private Department department;

    @Valid
    @Setter
    @NotNull
    @JsonBackReference("employee-expenseClaims")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_id", referencedColumnName = "id", nullable = false)
    private Employee employee;

    @JsonManagedReference("claim-records")
    @OneToMany(mappedBy = "claim", fetch =  FetchType.LAZY,
            cascade = {CascadeType.PERSIST, CascadeType.MERGE, CascadeType.REMOVE})
    private List<@Valid ApprovalRecord> approvalRecords = new ArrayList<>();

    @JsonManagedReference("item-claim")
    @OneToMany(mappedBy = "expenseClaim", fetch =  FetchType.LAZY,
            cascade = {CascadeType.PERSIST, CascadeType.MERGE, CascadeType.REMOVE})
    private List<@Valid ExpenseItem> expenseItems = new ArrayList<>();


    public void addExpenseItem(ExpenseItem item){
        item.setExpenseClaim(this);
        this.expenseItems.add(item);
    }

    public void removeExpenseItem(ExpenseItem item){
        this.expenseItems.remove(item);
        item.setExpenseClaim(null);
    }

    public void setExpenseItems(List<ExpenseItem> expenseItems) {
        for(ExpenseItem expenseItem : new ArrayList<>(this.expenseItems)) {
            removeExpenseItem(expenseItem);
        }

        if(expenseItems != null){
            expenseItems.forEach(this::addExpenseItem);
        }
    }

    public void addApprovalRecord(ApprovalRecord approvalRecord) {
        approvalRecord.setClaim(this);
        approvalRecords.add(approvalRecord);
    }

    public void removeApprovalRecord(ApprovalRecord approvalRecord) {
        this.approvalRecords.remove(approvalRecord);
        approvalRecord.setClaim(null);
    }

    public void setApprovalRecords(List<ApprovalRecord> approvalRecords){
        for (ApprovalRecord rec : new ArrayList<>(this.approvalRecords)) {
            removeApprovalRecord(rec);
        }

        if (approvalRecords != null){
            approvalRecords.forEach(this::addApprovalRecord);
        }
    }

    public String generateClaimNumber(){
        return "CLM-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    @PrePersist
    public void onCreate(){
        OffsetDateTime now = OffsetDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    public void onUpdate(){
        this.updatedAt = OffsetDateTime.now();
    }

    @Override
    public boolean equals(Object obj){
        if (this == obj) return true;
        if (obj == null || Hibernate.getClass(this) != Hibernate.getClass(obj)) return false;
        ExpenseClaim claim = (ExpenseClaim) obj;
        return this.id != null && this.id.equals(claim.getId());
    }

    @Override
    public int hashCode() {
        return Hibernate.getClass(this).hashCode();
    }

}
