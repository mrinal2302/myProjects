package com.sf.db.controller;

import com.sf.db.dto.ErrorResponse;
import com.sf.db.entity.Employee;
import com.sf.db.service.EmployeeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/employees")
@CrossOrigin(origins = "*", maxAge = 3600)
@Slf4j
public class EmployeeController {
    
    @Autowired
    private EmployeeService employeeService;
    
    /**
     * CREATE - Add new employee
     * Throws EmployeeValidationException if validation fails
     * Throws ResourceAlreadyExistsException if email already exists
     */
    @PostMapping
    public ResponseEntity<Employee> createEmployee(@RequestBody Employee employee) {
        log.info("Creating new employee: {}", employee.getEmail());
        Employee newEmployee = employeeService.createEmployee(employee);
        return new ResponseEntity<>(newEmployee, HttpStatus.CREATED);
    }
    
    /**
     * READ - Get all employees
     */
    @GetMapping
    public ResponseEntity<List<Employee>> getAllEmployees() {
        log.info("Fetching all employees");
        List<Employee> employees = employeeService.getAllEmployees();
        return new ResponseEntity<>(employees, HttpStatus.OK);
    }
    
    /**
     * READ - Get employee by ID
     * Throws EmployeeNotFoundException if employee doesn't exist
     * Throws BadRequestException if ID is invalid
     */
    @GetMapping("/{id}")
    public ResponseEntity<Employee> getEmployeeById(@PathVariable Long id) {
        log.info("Fetching employee with ID: {}", id);
        Optional<Employee> employee = employeeService.getEmployeeById(id);
        return employee.map(value -> new ResponseEntity<>(value, HttpStatus.OK))
                .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }
    
    /**
     * UPDATE - Update employee details
     * Throws EmployeeNotFoundException if employee doesn't exist
     * Throws EmployeeValidationException if validation fails
     * Throws BadRequestException if ID is invalid
     */
    @PutMapping("/{id}")
    public ResponseEntity<Employee> updateEmployee(@PathVariable Long id, @RequestBody Employee employeeDetails) {
        log.info("Updating employee with ID: {}", id);
        Employee updatedEmployee = employeeService.updateEmployee(id, employeeDetails);
        return new ResponseEntity<>(updatedEmployee, HttpStatus.OK);
    }
    
    /**
     * DELETE - Delete employee by ID
     * Throws EmployeeNotFoundException if employee doesn't exist
     * Throws BadRequestException if ID is invalid
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteEmployee(@PathVariable Long id) {
        log.info("Deleting employee with ID: {}", id);
        employeeService.deleteEmployee(id);
        return new ResponseEntity<>("Employee deleted successfully", HttpStatus.OK);
    }
    
    /**
     * SEARCH - Find employee by email
     * Throws EmployeeNotFoundException if employee doesn't exist
     * Throws BadRequestException if email is empty
     */
    @GetMapping("/search/email/{email}")
    public ResponseEntity<Employee> findByEmail(@PathVariable String email) {
        log.info("Searching employee by email: {}", email);
        Optional<Employee> employee = employeeService.findByEmail(email);
        return employee.map(value -> new ResponseEntity<>(value, HttpStatus.OK))
                .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }
    
    /**
     * SEARCH - Find employees by department
     * Throws EmployeeNotFoundException if no employees found
     * Throws BadRequestException if department is empty
     */
    @GetMapping("/search/department/{department}")
    public ResponseEntity<List<Employee>> findByDepartment(@PathVariable String department) {
        log.info("Searching employees by department: {}", department);
        List<Employee> employees = employeeService.findByDepartment(department);
        return new ResponseEntity<>(employees, HttpStatus.OK);
    }
    
    /**
     * SEARCH - Find employees by position
     * Throws EmployeeNotFoundException if no employees found
     * Throws BadRequestException if position is empty
     */
    @GetMapping("/search/position/{position}")
    public ResponseEntity<List<Employee>> findByPosition(@PathVariable String position) {
        log.info("Searching employees by position: {}", position);
        List<Employee> employees = employeeService.findByPosition(position);
        return new ResponseEntity<>(employees, HttpStatus.OK);
    }
    
    /**
     * SEARCH - Search employees by name
     * Throws EmployeeNotFoundException if no employees found
     * Throws BadRequestException if name is empty
     */
    @GetMapping("/search/name/{name}")
    public ResponseEntity<List<Employee>> searchByName(@PathVariable String name) {
        log.info("Searching employees by name containing: {}", name);
        List<Employee> employees = employeeService.searchEmployeesByName(name);
        return new ResponseEntity<>(employees, HttpStatus.OK);
    }
    
    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return new ResponseEntity<>("Employee API is running", HttpStatus.OK);
    }
}
