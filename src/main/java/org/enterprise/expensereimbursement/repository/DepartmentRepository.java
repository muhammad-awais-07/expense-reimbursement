package org.enterprise.expensereimbursement.repository;

import org.enterprise.expensereimbursement.dto.response.MultipleDepartmentResponseDto;
import org.enterprise.expensereimbursement.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface DepartmentRepository extends JpaRepository<Department, Long> {

    boolean existsDepartmentByCode(String code);
    boolean existsDepartmentByName(String name);

    @Query("""
    SELECT dep FROM Department dep
    LEFT JOIN FETCH dep.employees
    WHERE dep.id = :deptId
    """)
    Optional<Department> findByIdWithEmployees(@Param("deptId") Long id);

    @Query(
    """
    SELECT new org.enterprise.expensereimbursement.dto.response.MultipleDepartmentResponseDto(
    dep.id, dep.name, dep.code) FROM Department dep
    """)
    List<MultipleDepartmentResponseDto> findAllDepartments();

    @Modifying
    @Query(
    """
    DELETE FROM Department dept
    WHERE dept.id = :deptId
    """)
    void deleteDeptById(@Param("deptId") Long id);
}
