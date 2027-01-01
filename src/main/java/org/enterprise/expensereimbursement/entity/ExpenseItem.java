package org.enterprise.expensereimbursement.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.Hibernate;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Entity for "expense_items" table
 * @author muhammad-awais
 * */

@NoArgsConstructor
@Getter
@Table(name = "expense_items",
indexes = {@Index(name = "idx_budgets_dept_year", columnList = "department_id, fiscal_year")})
@Entity
public class ExpenseItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Setter
    @NotBlank
    @Column(name = "category", nullable = false, length = 50)
    private String category;


    @NotNull
    @Setter
    @Digits(integer = 13, fraction = 2)
    @DecimalMin(value = "0.00", message = "amount cannot be negative")
    @Column(name = "amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;

    @Setter
    @Column(name = "receipt_url")
    private String receiptUrl;

    @Setter
    @Column(name = "description")
    private String description;

    @Setter
    @NotNull
    @Column(name = "expense_date", nullable = false)
    private LocalDate expenseDate;

    @NotNull
    @Setter
    @JsonBackReference("item-claim")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "claim_id", referencedColumnName = "id", nullable = false)
    private ExpenseClaim expenseClaim;

    @PrePersist
    public void onCreate(){
        this.expenseDate = LocalDate.now();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || Hibernate.getClass(this) != Hibernate.getClass(obj)) return false;
        ExpenseItem item =  (ExpenseItem) obj;
        return id != null && id.equals(item.getId());
    }

    @Override
    public int hashCode() {
        return Hibernate.getClass(this).hashCode();
    }

}
