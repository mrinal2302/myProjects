package com.sf.db.service;

import com.sf.db.entity.Employee;
import com.sf.db.exception.BadRequestException;
import com.sf.db.exception.EmployeeNotFoundException;
import com.sf.db.exception.EmployeeValidationException;
import com.sf.db.exception.ResourceAlreadyExistsException;
import com.sf.db.repository.EmployeeRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@Slf4j
public class EmployeeServiceImpl implements EmployeeService {
    
    @Autowired
    private EmployeeRepository employeeRepository;
    
    /**
     * Create a new employee with validation
     * Throws EmployeeValidationException if validation fails
     * Throws ResourceAlreadyExistsException if employee with same email exists
     */
    @Override
    public Employee createEmployee(Employee employee) {
        log.info("Creating new employee: {}", employee.getEmail());
        
        // Validate required fields
        if (employee.getName() == null || employee.getName().trim().isEmpty()) {
            throw new EmployeeValidationException("Employee name is required");
        }
        if (employee.getEmail() == null || employee.getEmail().trim().isEmpty()) {
            throw new EmployeeValidationException("Employee email is required");
        }
        
        // Validate email format
        if (!employee.getEmail().matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            throw new EmployeeValidationException("Invalid email format");
        }
        
        // Check if employee with same email already exists
        Optional<Employee> existingEmployee = employeeRepository.findByEmail(employee.getEmail());
        if (existingEmployee.isPresent()) {
            throw new ResourceAlreadyExistsException(
                    "Employee with email '" + employee.getEmail() + "' already exists"
            );
        }
        
        log.info("Employee created successfully: {}", employee.getEmail());
        return employeeRepository.save(employee);
    }
    
    /**
     * Get employee by ID
     * Throws EmployeeNotFoundException if employee doesn't exist
     */
    @Override
    public Optional<Employee> getEmployeeById(Long id) {
        log.info("Fetching employee with ID: {}", id);
        
        if (id == null || id <= 0) {
            throw new BadRequestException("Employee ID must be a positive number");
        }
        
        return employeeRepository.findById(id)
                .or(() -> {
                    throw new EmployeeNotFoundException("Employee not found with ID: " + id);
                });
    }
    
    /**
     * Get all employees
     */
    @Override
    public List<Employee> getAllEmployees() {
        log.info("Fetching all employees");
        return employeeRepository.findAll();
    }
    
    /**
     * Update employee details
     * Throws EmployeeNotFoundException if employee doesn't exist
     * Throws EmployeeValidationException if validation fails
     */
    @Override
    public Employee updateEmployee(Long id, Employee employeeDetails) {
        log.info("Updating employee with ID: {}", id);
        
        if (id == null || id <= 0) {
            throw new BadRequestException("Employee ID must be a positive number");
        }
        
        Employee employee = employeeRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException("Employee not found with ID: " + id));
        
        // Update name with validation
        if (employeeDetails.getName() != null && !employeeDetails.getName().trim().isEmpty()) {
            employee.setName(employeeDetails.getName());
        }
        
        // Update email with validation and duplicate check
        if (employeeDetails.getEmail() != null && !employeeDetails.getEmail().trim().isEmpty()) {
            if (!employeeDetails.getEmail().matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
                throw new EmployeeValidationException("Invalid email format");
            }
            
            // Check if new email is already used by another employee
            Optional<Employee> existingEmployee = employeeRepository.findByEmail(employeeDetails.getEmail());
            if (existingEmployee.isPresent() && !existingEmployee.get().getId().equals(id)) {
                throw new ResourceAlreadyExistsException(
                        "Email '" + employeeDetails.getEmail() + "' is already in use"
                );
            }
            employee.setEmail(employeeDetails.getEmail());
        }
        
        // Update other fields
        if (employeeDetails.getPhone() != null) {
            employee.setPhone(employeeDetails.getPhone());
        }
        if (employeeDetails.getPosition() != null) {
            employee.setPosition(employeeDetails.getPosition());
        }
        if (employeeDetails.getSalary() != null) {
            if (employeeDetails.getSalary() < 0) {
                throw new EmployeeValidationException("Salary cannot be negative");
            }
            employee.setSalary(employeeDetails.getSalary());
        }
        if (employeeDetails.getDepartment() != null) {
            employee.setDepartment(employeeDetails.getDepartment());
        }
        
        log.info("Employee updated successfully with ID: {}", id);
        return employeeRepository.save(employee);
    }
    
    /**
     * Delete employee by ID
     * Throws EmployeeNotFoundException if employee doesn't exist
     */
    @Override
    public void deleteEmployee(Long id) {
        log.info("Deleting employee with ID: {}", id);
        
        if (id == null || id <= 0) {
            throw new BadRequestException("Employee ID must be a positive number");
        }
        
        // Verify employee exists before deleting
        if (!employeeRepository.existsById(id)) {
            throw new EmployeeNotFoundException("Employee not found with ID: " + id);
        }
        
        employeeRepository.deleteById(id);
        log.info("Employee deleted successfully with ID: {}", id);
    }
    
    /**
     * Find employee by email
     * Throws EmployeeNotFoundException if employee doesn't exist
     */
    @Override
    public Optional<Employee> findByEmail(String email) {
        log.info("Searching employee by email: {}", email);
        
        if (email == null || email.trim().isEmpty()) {
            throw new BadRequestException("Email parameter is required");
        }
        
        return employeeRepository.findByEmail(email)
                .or(() -> {
                    throw new EmployeeNotFoundException("Employee not found with email: " + email);
                });
    }
    
    /**
     * Find employees by department
     */
    @Override
    public List<Employee> findByDepartment(String department) {
        log.info("Searching employees by department: {}", department);
        
        if (department == null || department.trim().isEmpty()) {
            throw new BadRequestException("Department parameter is required");
        }
        
        List<Employee> employees = employeeRepository.findByDepartment(department);
        
        if (employees.isEmpty()) {
            throw new EmployeeNotFoundException("No employees found in department: " + department);
        }
        
        return employees;
    }
    
    /**
     * Find employees by position
     */
    @Override
    public List<Employee> findByPosition(String position) {
        log.info("Searching employees by position: {}", position);
        
        if (position == null || position.trim().isEmpty()) {
            throw new BadRequestException("Position parameter is required");
        }
        
        List<Employee> employees = employeeRepository.findByPosition(position);
        
        if (employees.isEmpty()) {
            throw new EmployeeNotFoundException("No employees found with position: " + position);
        }
        
        return employees;
    }
    
    /**
     * Search employees by name
     */
    @Override
    public List<Employee> searchEmployeesByName(String name) {
        log.info("Searching employees by name containing: {}", name);
        
        if (name == null || name.trim().isEmpty()) {
            throw new BadRequestException("Name parameter is required for search");
        }
        
        List<Employee> employees = employeeRepository.findByNameContainingIgnoreCase(name);
        
        if (employees.isEmpty()) {
            throw new EmployeeNotFoundException("No employees found with name containing: " + name);
        }
        
        return employees;
    }
}
