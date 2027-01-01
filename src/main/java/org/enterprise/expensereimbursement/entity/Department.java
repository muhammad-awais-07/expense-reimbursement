package org.enterprise.expensereimbursement.entity;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.Hibernate;
import org.hibernate.annotations.CacheConcurrencyStrategy;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entity for "departments" table
 * @author muhammad-awais
 * */

@NoArgsConstructor
@Getter
@Entity
@Table(name = "departments")
public class Department {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Setter
    @Column(name = "name", nullable = false, unique = true, length = 100)
    private String name;

    @NotBlank
    @Setter
    @Pattern(regexp = "^DEP-[A-Z]{3,4}-\\d+$")
    @Column(name = "code", nullable = false, unique = true, length = 20)
    private String code;

    @NotNull
    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @JsonManagedReference("department-employees")
    @OneToMany(mappedBy = "department", fetch = FetchType.LAZY,
            cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private List<@Valid Employee> employees = new ArrayList<>();

    @JsonManagedReference("department-departmentBudget")
    @OneToMany(mappedBy = "department", fetch = FetchType.LAZY,
       cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private List<@Valid DepartmentBudget> budgets = new ArrayList<>();

    @JsonManagedReference("department-expenseClaims")
    @OneToMany(mappedBy = "department", fetch = FetchType.LAZY)
    private List<@Valid ExpenseClaim> expenseClaims = new ArrayList<>();

    @PrePersist
    protected void onCreate(){
        this.createdAt = OffsetDateTime.now();
    }

    public void addExpenseClaim(ExpenseClaim expenseClaim){
        expenseClaim.setDepartment(this);
        this.expenseClaims.add(expenseClaim);
    }

    public void removeExpenseClaim(ExpenseClaim expenseClaim){
        this.expenseClaims.remove(expenseClaim);
        expenseClaim.setDepartment(null);
    }

    public void setExpenseClaims(List<ExpenseClaim> expenseClaims){
        for (ExpenseClaim claim : new ArrayList<>(this.expenseClaims)) {
            removeExpenseClaim(claim);
        }
        if (expenseClaims != null) {
            expenseClaims.forEach(this::addExpenseClaim);
        }
    }

    public void addDepartmentBudget(DepartmentBudget departmentBudget){
        departmentBudget.setDepartment(this);
        this.budgets.add(departmentBudget);
    }

    public void removeDepartmentBudget(DepartmentBudget departmentBudget){
        budgets.remove(departmentBudget);
        departmentBudget.setDepartment(null);
    }

    public void setBudgets(List<DepartmentBudget> budgets){
        for(DepartmentBudget db : new ArrayList<>(this.budgets)){
            removeDepartmentBudget(db);
        }
        if (budgets != null) {
           budgets.forEach(this::addDepartmentBudget);
        }
    }

    public void addEmployee(Employee employee){
        employee.setDepartment(this);
        this.employees.add(employee);
    }

    public void removeEmployee(Employee employee){
        this.employees.remove(employee);
        employee.setDepartment(null);
    }

    public void setEmployees(List<Employee> employees){
        for(Employee emp: new ArrayList<>(this.employees)){
            removeEmployee(emp);
        }
        if (employees != null){
            employees.forEach(this::addEmployee);
        }
    }

    @Override
    public boolean equals(Object obj){
        if (this == obj)
            return true;
        if (obj == null || Hibernate.getClass(this) != Hibernate.getClass(obj))
            return false;
        Department dept = (Department) obj;
        return this.id != null && this.id.equals(dept.getId());
    }

    @Override
    public int hashCode(){
        return Hibernate.getClass(this).hashCode();
    }

}
