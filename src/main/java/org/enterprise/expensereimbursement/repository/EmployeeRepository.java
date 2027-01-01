package org.enterprise.expensereimbursement.repository;

import io.micrometer.observation.annotation.Observed;
import org.enterprise.expensereimbursement.dto.response.MultipleEmployeeResponseDto;
import org.enterprise.expensereimbursement.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    boolean existsEmployeeByEmail(String email);


    @Observed(
            name = "employee.query.findAll",
            contextualName = "find-all-employees-by-id"
    )
    @Query("""
            SELECT new org.enterprise.expensereimbursement.dto.response.MultipleEmployeeResponseDto(
            emp.id, CONCAT(emp.firstName, ' ', emp.lastName), emp.employeeRole, emp.email) FROM Employee emp
            WHERE emp.department.id = :deptId
            """)
    List<MultipleEmployeeResponseDto> findAll(@Param("deptId") Long id);

    @Query(
    """
    SELECT DISTINCT emp FROM Employee emp LEFT JOIN FETCH emp.expenseClaims
    WHERE emp.id IN :empIds
    """)
    List<Employee> fetchAllWithClaims(@Param("empIds") List<Long> employeeIds);

    @Query(
    """
    SELECT emp FROM Employee emp LEFT JOIN FETCH emp.expenseClaims
    WHERE emp.id = :empId
    """)
    Optional<Employee> findByIdWithClaims(@Param("empId") Long empId);

    @Query(
    """
    SELECT DISTINCT emp FROM Employee emp
    LEFT JOIN FETCH emp.reportingEmployees
    WHERE emp.id = :managerId
    """)
    Employee getManagerWithEmployeesById(@Param("managerId") Long id);

    @Modifying
    @Query(
    """
    DELETE FROM Employee emp
    WHERE emp.id = :empId
    """)
    void deleteEmpById(@Param("empId") Long id);
}
