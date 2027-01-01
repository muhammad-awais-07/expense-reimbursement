package org.enterprise.expensereimbursement.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.enterprise.expensereimbursement.constant.EmployeeRole;
import org.hibernate.Hibernate;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.hibernate.annotations.JdbcType;
import org.hibernate.dialect.type.PostgreSQLEnumJdbcType;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Entity for "employees" table
 * @author muhammad-awais
 * */

@NoArgsConstructor
@Getter
@Entity
@Table(name = "employees")
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Setter
    @NotBlank
    @Column(name = "first_name", nullable = false, length = 50)
    private String firstName;

    @Setter
    @NotBlank
    @Column(name = "last_name", nullable = false, length = 50)
    private String lastName;

    @Setter
    @NotBlank
    @Email
    @Column(name = "email", nullable = false, length = 100, unique = true)
    private String email;

    @NotNull
    @Setter
    @Enumerated(EnumType.STRING)
    @JdbcType(PostgreSQLEnumJdbcType.class)
    @Column(name = "role", columnDefinition = "employee_role", nullable = false)
    private EmployeeRole employeeRole;

    @NotNull
    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @Valid
    @Setter
    @JsonBackReference("department-employees")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id", referencedColumnName = "id", nullable = false)
    private Department department;

    @Valid
    @JsonBackReference("employee-manager")
    @Setter
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "manager_id")
    private Employee manager;

    @JsonManagedReference("employee-manager")
    @OneToMany(mappedBy = "manager", fetch = FetchType.LAZY)
    private List<@Valid Employee> reportingEmployees =  new ArrayList<>();

    @JsonManagedReference("employee-expenseClaims")
    @OneToMany(mappedBy = "employee", fetch = FetchType.LAZY,
            cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private List<@Valid ExpenseClaim> expenseClaims =  new ArrayList<>();

    @JsonManagedReference("claim-employee")
    @OneToMany(mappedBy = "approver", fetch = FetchType.LAZY,
            cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private List<@Valid ApprovalRecord> approvalRecords =  new ArrayList<>();

    public void addApprovalRecord(ApprovalRecord approvalRecord) {
        approvalRecord.setApprover(this);
        approvalRecords.add(approvalRecord);
    }

    public void removeApprovalRecord(ApprovalRecord approvalRecord) {
        this.approvalRecords.remove(approvalRecord);
        approvalRecord.setApprover(null);
    }

    public void setApprovalRecords(List<ApprovalRecord> approvalRecords){
        for (ApprovalRecord rec : new ArrayList<>(this.approvalRecords)) {
            removeApprovalRecord(rec);
        }

        if (approvalRecords != null){
            approvalRecords.forEach(this::addApprovalRecord);
        }
    }

    public void addExpenseClaim(ExpenseClaim expenseClaim) {
        expenseClaim.setEmployee(this);
        this.expenseClaims.add(expenseClaim);
    }

    public void removeExpenseClaim(ExpenseClaim expenseClaim) {
        this.expenseClaims.remove(expenseClaim);
        expenseClaim.setEmployee(null);
    }

    public void setExpenseClaims(List<ExpenseClaim> expenseClaims) {
        for (ExpenseClaim claim : new ArrayList<>(this.expenseClaims)) {
            removeExpenseClaim(claim);
        }

        if (expenseClaims != null){
            expenseClaims.forEach(this::addExpenseClaim);
        }
    }

    public void addReportingEmployee(Employee employee) {
        employee.setManager(this);
        this.reportingEmployees.add(employee);
    }

    public void removeReportingEmployee(Employee employee) {
        this.reportingEmployees.remove(employee);
        employee.setManager(null);
    }

    public void setReportingEmployees(List<Employee> employees) {
        for(Employee emp: new ArrayList<>(this.reportingEmployees)){
            removeReportingEmployee(emp);
        }

        if (employees != null){
            employees.forEach(this::addReportingEmployee);
        }
    }

    @PrePersist
    protected void onCreate(){
        this.createdAt = OffsetDateTime.now();
    }

    @Override
    public boolean equals(Object obj){
        if (this == obj)
            return true;
        if (obj == null || Hibernate.getClass(this) != Hibernate.getClass(obj))
            return false;
        Employee emp = (Employee) obj;
        return this.id != null && this.id.equals(emp.getId());
    }

    @Override
    public int hashCode(){
        return org.hibernate.Hibernate.getClass(this).hashCode();
    }

}


