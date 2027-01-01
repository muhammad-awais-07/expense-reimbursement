package org.enterprise.expensereimbursement.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.Hibernate;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

/**
 * Entity for "department_budgets" table
 * @author muhammad-awais
 * */

@Entity
@Getter
@NoArgsConstructor
    @Table(name = "department_budgets",
    uniqueConstraints = {
            @UniqueConstraint(
                    name = "uq_dept_fiscal_year",
                    columnNames = {"department_id", "fiscal_year"})
    },
    check = @CheckConstraint(
            name = "chk_spent_not_exceed_allocated",
            constraint = "spent_amount <= allocated_amount"))
public class DepartmentBudget {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @Setter
    @Min(1000)
    @Max(5000)
    @Column(name = "fiscal_year")
    private Integer fiscalYear;

    @NotNull
    @Setter
    @DecimalMin(value = "0.00", message = "allocated amount cannot be negative")
    @Digits(integer = 13, fraction = 2)
    @Column(name = "allocated_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal allocatedAmount;

    @NotNull
    @Setter
    @Digits(integer = 13, fraction = 2)
    @DecimalMin(value = "0.00", message = "spent amount cannot be negative")
    @Column(name = "spent_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal spentAmount;

    @NotNull
    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @Valid
    @Setter
    @JsonBackReference("department-departmentBudget")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id", referencedColumnName = "id", nullable = false)
    private Department department;

    @PrePersist
    public void onCreate(){
        this.createdAt = OffsetDateTime.now();
    }

    @Override
    public boolean equals(Object obj){
        if (this == obj) return true;
        if (obj == null || Hibernate.getClass(this) != Hibernate.getClass(obj)) return false;
        DepartmentBudget departmentBudget = (DepartmentBudget)obj;
        return this.id != null &&  this.id.equals(departmentBudget.getId());
    }

    @Override
    public int hashCode() {
        return Hibernate.getClass(this).hashCode();
    }
}
