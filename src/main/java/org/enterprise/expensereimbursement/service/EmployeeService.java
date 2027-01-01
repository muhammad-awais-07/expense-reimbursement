package org.enterprise.expensereimbursement.service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import org.enterprise.expensereimbursement.constant.EmployeeRole;
import org.enterprise.expensereimbursement.dto.request.EmployeeRequestDto;
import org.enterprise.expensereimbursement.dto.response.MultipleEmployeeResponseDto;
import org.enterprise.expensereimbursement.dto.response.SingleEmployeeResponseDto;
import org.enterprise.expensereimbursement.entity.ApprovalRecord;
import org.enterprise.expensereimbursement.entity.Department;
import org.enterprise.expensereimbursement.entity.Employee;
import org.enterprise.expensereimbursement.entity.ExpenseClaim;
import org.enterprise.expensereimbursement.exception.DuplicateResourceException;
import org.enterprise.expensereimbursement.exception.ResourceNotAllowedException;
import org.enterprise.expensereimbursement.exception.ResourceNotFoundException;
import org.enterprise.expensereimbursement.mapper.EmployeeMapper;
import org.enterprise.expensereimbursement.repository.DepartmentRepository;
import org.enterprise.expensereimbursement.repository.EmployeeRepository;
import org.enterprise.expensereimbursement.repository.ExpenseClaimRepository;
import org.hibernate.Hibernate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final EmployeeMapper employeeMapper;
    private final ExpenseClaimRepository expenseClaimRepository;

    @PersistenceContext
    private final EntityManager entityManager;

    @Transactional
    public SingleEmployeeResponseDto createEmployee(EmployeeRequestDto employeeRequestDto){

        boolean isExists = employeeRepository.existsEmployeeByEmail(employeeRequestDto.email());
        if (isExists){
            throw new DuplicateResourceException("Employee", "email", employeeRequestDto.email());
        }

       Long departmentId = employeeRequestDto.departmentId();
       Department department = departmentRepository.findById(departmentId)
               .orElseThrow(() -> new ResourceNotFoundException("Department", "departmentId", String.valueOf(departmentId)));

        /*
        * If we were to create an executive whose manager does not exist, a simple approach will fail here because, we won't
        * be able to create. So we are hydrating the approach now! If managerId is passed, then we create an employee
        *  with such manager, otherwise not.
        *
        * However, this approach raises a case where a malicious request is if sent with managerId:null, employeeRole:ADMIN, then
        * the user might get privilege access.
        *
        * The case can be fixed, when security layer is integrated into this project!
        * */

        /*
         * If we have an employee with role either null, then default will be "Employee". However, assuming we have this role
         * and if its manager ID is null, the employee shouldn't be created!
         * */

       Long managerId = employeeRequestDto.managerId();

       EmployeeRole role = (employeeRequestDto.employeeRole() != null) ?
               EmployeeRole.valueOf(employeeRequestDto.employeeRole().toUpperCase()) : EmployeeRole.EMPLOYEE;

       if(role == EmployeeRole.EMPLOYEE && managerId == null)
               throw new ResourceNotAllowedException("Employee", "managerId");

       Employee manager = null;
       if (managerId != null){ // find manager of an employee
           manager = employeeRepository.findById(managerId)
                   .orElseThrow(() -> new ResourceNotFoundException("Employee", "managerId", String.valueOf(managerId)));
       }

       Employee employee = employeeMapper.mapToEntity(employeeRequestDto, department, manager);
       employee.setEmployeeRole(role);

        Employee savedEmployee = employeeRepository.save(employee);
       return employeeMapper.mapToSingleResponseDto(savedEmployee);
    }

    @Transactional(readOnly = true)
    public SingleEmployeeResponseDto getEmployeeById(Long id){

        // Query - 01 fetch employee and their claims
        Employee employee = employeeRepository.findByIdWithClaims(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", "id", String.valueOf(id)));

        // Query - 02 fetch reporting employees and their claims [Optional if Role=Employee]
        if (employee.getEmployeeRole() == EmployeeRole.MANAGER)
           employeeRepository.getManagerWithEmployeesById(id);

        List<ExpenseClaim> allClaims = new ArrayList<>(employee.getExpenseClaims());

        // Query 03 fetch Expense Items on each claim
        if(!allClaims.isEmpty())
            expenseClaimRepository.fetchClaimsWithItems(allClaims);
        return employeeMapper.mapToSingleResponseDto(employee);
    }

    /**
     * Retrieves all employees!
     * @param id {@link Department} whose employees are to be fetched
     * @return {@code List<MultipleEmployeeResponseDto>}
     * */
    @Transactional(readOnly = true)
    public List<MultipleEmployeeResponseDto> getAllEmployees(Long id){
        List<MultipleEmployeeResponseDto> employees = employeeRepository.findAll(id);
        if (employees.isEmpty())
            return List.of();
        else
            return employees;
    }


    /**
     * Deletes an employee by its Id
     * @param id {@link Employee}
     * */
    @Transactional
    public void deleteById(Long id){
        Optional<Employee> employee = employeeRepository.findById(id);
        if (employee.isEmpty())
            throw new ResourceNotFoundException("Employee", "Id", String.valueOf(id));

        List<Employee> reportingEmployees = employee.get().getReportingEmployees();
        EmployeeRole role = employee.get().getEmployeeRole();
        if (role == EmployeeRole.MANAGER) {
            for (Employee emp : reportingEmployees) {
                emp.setManager(null);
                entityManager.detach(emp);
            }
        }
        employeeRepository.deleteEmpById(id);

        boolean isExpenseClaimCollectionInitialized = Hibernate.isInitialized(employee.get().getExpenseClaims());
        boolean isApprovalRecordsCollectionInitialized = Hibernate.isInitialized(employee.get().getApprovalRecords());

        if (isExpenseClaimCollectionInitialized){
            for (ExpenseClaim clm : employee.get().getExpenseClaims())
                 entityManager.detach(clm);
        }

        if (isApprovalRecordsCollectionInitialized){
            for (ApprovalRecord rec : employee.get().getApprovalRecords())
                entityManager.detach(rec);
        }
        entityManager.detach(employee.get());
    }
}
