package org.enterprise.expensereimbursement.repository;

import org.enterprise.expensereimbursement.entity.DepartmentBudget;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DepartmentBudgetRepository extends JpaRepository<DepartmentBudget, Long> {

    List<DepartmentBudget> getDepartmentBudgetsByDepartmentId(Long departmentId);
}
