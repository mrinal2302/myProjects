EXCEPTION HANDLING WITH @ControllerAdvice AND ExceptionMapper
==============================================================

PROJECT STRUCTURE:
------------------
com.sf.db
├── controller
│   └── EmployeeController.java (UPDATED - removed try-catch)
├── service
│   ├── EmployeeService.java (interface)
│   └── EmployeeServiceImpl.java (UPDATED - throws custom exceptions)
├── entity
│   └── Employee.java
├── repository
│   └── EmployeeRepository.java
├── exception (NEW PACKAGE)
│   ├── EmployeeNotFoundException.java
│   ├── EmployeeValidationException.java
│   ├── ResourceAlreadyExistsException.java
│   ├── BadRequestException.java
│   ├── mapper (NEW PACKAGE)
│   │   └── ExceptionMapper.java
│   └── handler (NEW PACKAGE)
│       └── GlobalExceptionHandler.java
├── dto (NEW PACKAGE)
│   └── ErrorResponse.java
└── SpringBootConnectWithDbApplication.java


ARCHITECTURE OVERVIEW:
----------------------

1. CUSTOM EXCEPTIONS (exception package)
   ├── EmployeeNotFoundException
   │   └── Thrown when employee not found (404)
   ├── EmployeeValidationException
   │   └── Thrown when validation fails (400)
   ├── ResourceAlreadyExistsException
   │   └── Thrown when resource already exists (409)
   └── BadRequestException
       └── Thrown when request contains invalid data (400)

2. EXCEPTION MAPPER (exception/mapper/ExceptionMapper.java)
   - Converts exceptions to ErrorResponse objects
   - Centralizes mapping logic
   - Handles HTTP status codes
   - Logs exceptions for debugging

3. GLOBAL EXCEPTION HANDLER (exception/handler/GlobalExceptionHandler.java)
   - @ControllerAdvice for application-wide exception handling
   - @ExceptionHandler methods for each exception type
   - Delegates to ExceptionMapper for mapping
   - Extracts request path from WebRequest

4. ERROR RESPONSE DTO (dto/ErrorResponse.java)
   - Standard error response model
   - Contains: status, message, error, path, timestamp, exception, details


HOW IT WORKS:
--------------

1. Exception is thrown from service or controller
2. GlobalExceptionHandler @ControllerAdvice catches it
3. Appropriate @ExceptionHandler method is invoked
4. ExceptionMapper converts exception to ErrorResponse
5. ResponseEntity with ErrorResponse and HTTP status is returned

Example Flow:
    Service → throw EmployeeNotFoundException("Employee not found with ID: 5")
    ↓
    Controller catches it (no try-catch needed)
    ↓
    GlobalExceptionHandler.handleEmployeeNotFoundException()
    ↓
    ExceptionMapper.mapEmployeeNotFoundException()
    ↓
    ErrorResponse { status: 404, message: "...", error: "Employee Not Found", ... }
    ↓
    Client receives JSON response with 404 status


CUSTOM EXCEPTIONS EXPLAINED:
----------------------------

1. EmployeeNotFoundException
   Thrown when: Employee not found by ID, email, or search criteria
   HTTP Status: 404 NOT_FOUND
   
   Usage in Service:
   ```java
   if (!employeeRepository.existsById(id)) {
       throw new EmployeeNotFoundException("Employee not found with ID: " + id);
   }
   ```

2. EmployeeValidationException
   Thrown when: Input validation fails (empty name, invalid email, negative salary)
   HTTP Status: 400 BAD_REQUEST
   
   Usage in Service:
   ```java
   if (employee.getName() == null || employee.getName().trim().isEmpty()) {
       throw new EmployeeValidationException("Employee name is required");
   }
   if (!employee.getEmail().matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
       throw new EmployeeValidationException("Invalid email format");
   }
   if (employee.getSalary() < 0) {
       throw new EmployeeValidationException("Salary cannot be negative");
   }
   ```

3. ResourceAlreadyExistsException
   Thrown when: Duplicate resource (employee with same email)
   HTTP Status: 409 CONFLICT
   
   Usage in Service:
   ```java
   Optional<Employee> existing = employeeRepository.findByEmail(employee.getEmail());
   if (existing.isPresent()) {
       throw new ResourceAlreadyExistsException(
           "Employee with email '" + employee.getEmail() + "' already exists"
       );
   }
   ```

4. BadRequestException
   Thrown when: Invalid request parameters (negative ID, empty search term)
   HTTP Status: 400 BAD_REQUEST
   
   Usage in Service:
   ```java
   if (id == null || id <= 0) {
       throw new BadRequestException("Employee ID must be a positive number");
   }
   if (email == null || email.trim().isEmpty()) {
       throw new BadRequestException("Email parameter is required");
   }
   ```


ERROR RESPONSE FORMAT:
---------------------

All exceptions return standardized ErrorResponse JSON:

{
  "status": 404,
  "message": "Employee not found with ID: 5",
  "error": "Employee Not Found",
  "path": "/api/employees/5",
  "timestamp": "2024-01-15T10:30:45.123456",
  "exception": "EmployeeNotFoundException",
  "details": null
}

Fields:
- status: HTTP status code
- message: Detailed error message
- error: Error category
- path: Request path that caused error
- timestamp: When error occurred
- exception: Exception class name
- details: Additional details (usually null)


SERVICE LAYER CHANGES:
----------------------

Key changes in EmployeeServiceImpl:

1. CREATE EMPLOYEE:
   ✓ Validates name (required, non-empty)
   ✓ Validates email (required, format check)
   ✓ Checks for duplicate email
   ✓ Throws EmployeeValidationException or ResourceAlreadyExistsException

   public Employee createEmployee(Employee employee) {
       if (employee.getName() == null || employee.getName().trim().isEmpty()) {
           throw new EmployeeValidationException("Employee name is required");
       }
       if (!employee.getEmail().matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
           throw new EmployeeValidationException("Invalid email format");
       }
       Optional<Employee> existing = employeeRepository.findByEmail(employee.getEmail());
       if (existing.isPresent()) {
           throw new ResourceAlreadyExistsException("Email already exists");
       }
       return employeeRepository.save(employee);
   }

2. GET EMPLOYEE BY ID:
   ✓ Validates ID (positive number)
   ✓ Throws EmployeeNotFoundException if not found
   ✓ Throws BadRequestException for invalid ID

   public Optional<Employee> getEmployeeById(Long id) {
       if (id == null || id <= 0) {
           throw new BadRequestException("Employee ID must be positive");
       }
       return employeeRepository.findById(id)
           .orElseThrow(() -> new EmployeeNotFoundException("Employee not found"));
   }

3. UPDATE EMPLOYEE:
   ✓ Validates ID and data
   ✓ Checks for duplicate email (if changing email)
   ✓ Validates salary (no negative values)
   ✓ Throws appropriate exceptions

4. DELETE EMPLOYEE:
   ✓ Validates ID
   ✓ Checks if employee exists before deleting
   ✓ Throws EmployeeNotFoundException if not found

5. SEARCH METHODS (by email, department, position, name):
   ✓ Validates search parameter (non-empty)
   ✓ Throws EmployeeNotFoundException if no results
   ✓ Throws BadRequestException for empty parameters


CONTROLLER LAYER CHANGES:
-------------------------

Changes in EmployeeController:

BEFORE:
-------
@PostMapping
public ResponseEntity<?> createEmployee(@RequestBody Employee employee) {
    try {
        Employee newEmployee = employeeService.createEmployee(employee);
        return new ResponseEntity<>(newEmployee, HttpStatus.CREATED);
    } catch (Exception e) {
        return new ResponseEntity<>("Error: " + e.getMessage(), HttpStatus.BAD_REQUEST);
    }
}

AFTER:
------
@PostMapping
public ResponseEntity<Employee> createEmployee(@RequestBody Employee employee) {
    Employee newEmployee = employeeService.createEmployee(employee);
    return new ResponseEntity<>(newEmployee, HttpStatus.CREATED);
}

Benefits:
- Cleaner, more readable code
- No try-catch blocks needed
- Exception handling is centralized
- Proper HTTP status codes
- Consistent error responses


EXCEPTION HANDLER ENDPOINTS:
----------------------------

HTTP Endpoints and their possible exceptions:

1. POST /api/employees (Create)
   - 201 CREATED: Success
   - 400 BAD_REQUEST: EmployeeValidationException
   - 409 CONFLICT: ResourceAlreadyExistsException
   - 400 BAD_REQUEST: BadRequestException
   - 500 INTERNAL_SERVER_ERROR: Other exceptions

2. GET /api/employees (Get all)
   - 200 OK: Success
   - 500 INTERNAL_SERVER_ERROR: Any exception

3. GET /api/employees/{id} (Get by ID)
   - 200 OK: Success
   - 400 BAD_REQUEST: BadRequestException (invalid ID)
   - 404 NOT_FOUND: EmployeeNotFoundException
   - 500 INTERNAL_SERVER_ERROR: Other exceptions

4. PUT /api/employees/{id} (Update)
   - 200 OK: Success
   - 400 BAD_REQUEST: EmployeeValidationException
   - 404 NOT_FOUND: EmployeeNotFoundException
   - 409 CONFLICT: ResourceAlreadyExistsException
   - 500 INTERNAL_SERVER_ERROR: Other exceptions

5. DELETE /api/employees/{id} (Delete)
   - 200 OK: Success
   - 400 BAD_REQUEST: BadRequestException (invalid ID)
   - 404 NOT_FOUND: EmployeeNotFoundException
   - 500 INTERNAL_SERVER_ERROR: Other exceptions

6. GET /api/employees/search/email/{email} (Search by email)
   - 200 OK: Success
   - 400 BAD_REQUEST: BadRequestException (empty email)
   - 404 NOT_FOUND: EmployeeNotFoundException
   - 500 INTERNAL_SERVER_ERROR: Other exceptions

7. GET /api/employees/search/department/{department}
   - 200 OK: Success
   - 400 BAD_REQUEST: BadRequestException (empty department)
   - 404 NOT_FOUND: EmployeeNotFoundException
   - 500 INTERNAL_SERVER_ERROR: Other exceptions

8. GET /api/employees/search/position/{position}
   - 200 OK: Success
   - 400 BAD_REQUEST: BadRequestException (empty position)
   - 404 NOT_FOUND: EmployeeNotFoundException
   - 500 INTERNAL_SERVER_ERROR: Other exceptions

9. GET /api/employees/search/name/{name}
   - 200 OK: Success
   - 400 BAD_REQUEST: BadRequestException (empty name)
   - 404 NOT_FOUND: EmployeeNotFoundException
   - 500 INTERNAL_SERVER_ERROR: Other exceptions


TESTING WITH CURL:
-------------------

1. Test EmployeeValidationException:
   curl -X POST http://localhost:8080/api/employees \
     -H "Content-Type: application/json" \
     -d '{"name": "", "email": "test@example.com"}'
   
   Response (400):
   {
     "status": 400,
     "message": "Employee name is required",
     "error": "Validation Error",
     "path": "/api/employees",
     "timestamp": "2024-01-15T10:30:45.123456",
     "exception": "EmployeeValidationException"
   }

2. Test ResourceAlreadyExistsException:
   curl -X POST http://localhost:8080/api/employees \
     -H "Content-Type: application/json" \
     -d '{"name": "John", "email": "existing@example.com"}'
   
   Response (409):
   {
     "status": 409,
     "message": "Employee with email 'existing@example.com' already exists",
     "error": "Resource Already Exists",
     "path": "/api/employees",
     "timestamp": "2024-01-15T10:30:45.123456",
     "exception": "ResourceAlreadyExistsException"
   }

3. Test EmployeeNotFoundException:
   curl http://localhost:8080/api/employees/999
   
   Response (404):
   {
     "status": 404,
     "message": "Employee not found with ID: 999",
     "error": "Employee Not Found",
     "path": "/api/employees/999",
     "timestamp": "2024-01-15T10:30:45.123456",
     "exception": "EmployeeNotFoundException"
   }

4. Test BadRequestException:
   curl http://localhost:8080/api/employees/-5
   
   Response (400):
   {
     "status": 400,
     "message": "Employee ID must be a positive number",
     "error": "Bad Request",
     "path": "/api/employees/-5",
     "timestamp": "2024-01-15T10:30:45.123456",
     "exception": "BadRequestException"
   }


ADDING NEW EXCEPTIONS:
----------------------

To add a new custom exception type:

1. Create exception class:
   ```java
   public class YourException extends RuntimeException {
       public YourException(String message) {
           super(message);
       }
       public YourException(String message, Throwable cause) {
           super(message, cause);
       }
   }
   ```

2. Add mapping method to ExceptionMapper:
   ```java
   public ErrorResponse mapYourException(YourException ex, String path) {
       log.error("Your error: {}", ex.getMessage());
       return ErrorResponse.builder()
           .status(HttpStatus.YOUR_STATUS.value())
           .message(ex.getMessage())
           .error("Your Error Description")
           .path(path)
           .exception(YourException.class.getSimpleName())
           .timestamp(LocalDateTime.now())
           .build();
   }
   ```

3. Add @ExceptionHandler to GlobalExceptionHandler:
   ```java
   @ExceptionHandler(YourException.class)
   public ResponseEntity<ErrorResponse> handleYourException(
       YourException ex, WebRequest request) {
       String path = getRequestPath(request);
       ErrorResponse errorResponse = exceptionMapper.mapYourException(ex, path);
       return new ResponseEntity<>(errorResponse, HttpStatus.YOUR_STATUS);
   }
   ```


BENEFITS OF THIS APPROACH:
--------------------------

✓ Single responsibility: Each class has one job
✓ Centralized exception handling: All errors handled in one place
✓ Consistent error format: All errors return same structure
✓ Proper HTTP status codes: Each error has appropriate HTTP status
✓ Clean controller code: No try-catch blocks in controllers
✓ Easy to test: Exception behavior is isolated
✓ Logging: All exceptions are logged for debugging
✓ Extensible: Easy to add new exception types
✓ Maintainable: Changes to error format only need to be made once
✓ Separates concerns: Service validates, handler responds


LOGGING:
--------

All exceptions are logged with @Slf4j:

Service Logger:
- log.info("Creating new employee: {}", employee.getEmail());
- log.error("Validation error: {}", ex.getMessage());

ExceptionMapper Logger:
- log.error("Employee not found: {}", ex.getMessage());
- log.error("Internal server error", ex);

GlobalExceptionHandler inherits logging from ExceptionMapper


FILES CREATED/MODIFIED:
-----------------------

NEW FILES:
- exception/EmployeeNotFoundException.java
- exception/EmployeeValidationException.java
- exception/ResourceAlreadyExistsException.java
- exception/BadRequestException.java
- exception/mapper/ExceptionMapper.java
- exception/handler/GlobalExceptionHandler.java
- dto/ErrorResponse.java

MODIFIED FILES:
- service/EmployeeServiceImpl.java (added exception throwing and validation)
- controller/EmployeeController.java (removed try-catch blocks)
