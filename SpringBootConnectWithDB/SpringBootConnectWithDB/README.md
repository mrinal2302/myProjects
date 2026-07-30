# Employee Management System - Spring Boot with MySQL CRUD

This is a complete **Employee Management System** built with Spring Boot that connects to MySQL and provides full CRUD operations.

## 🎯 Features

✅ **Create** - Add new employees  
✅ **Read** - Retrieve employees by ID or list all  
✅ **Update** - Modify employee information  
✅ **Delete** - Remove employees from database  
✅ **Search** - Find employees by email, department, position, or name  
✅ **Exception Handling** - Proper error responses  
✅ **REST API** - RESTful endpoints for all operations  

---

## 🏗️ Project Structure

```
SpringBootConnectWithDB/
├── src/main/java/com/sf/db/
│   ├── controller/
│   │   └── EmployeeController.java      # REST API endpoints
│   ├── entity/
│   │   └── Employee.java                # JPA Entity
│   ├── repository/
│   │   └── EmployeeRepository.java      # Data Access Layer
│   ├── service/
│   │   ├── EmployeeService.java         # Service Interface
│   │   └── EmployeeServiceImpl.java      # Service Implementation
│   └── SpringBootConnectWithDbApplication.java
├── src/main/resources/
│   ├── application.yml                  # Configuration (YAML)
│   └── application.properties           # Configuration (Properties)
└── pom.xml                              # Maven Dependencies
```

---

## 📦 Dependencies

- **Spring Boot 4.1.0**
- **Spring Data JPA** - ORM
- **MySQL Connector J** - Database Driver
- **Lombok** - Reduce boilerplate code
- **Hibernate Core** - JPA Implementation

---

## 🗄️ Database Configuration

### MySQL Setup

```sql
-- Create database
CREATE DATABASE employee_db;

-- Use database
USE employee_db;

-- Create employees table (auto-created by Hibernate)
-- But you can manually create:
CREATE TABLE employees (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    emp_name VARCHAR(100) NOT NULL,
    emp_email VARCHAR(100) UNIQUE NOT NULL,
    emp_phone VARCHAR(20),
    emp_position VARCHAR(100),
    emp_salary DOUBLE,
    emp_department VARCHAR(100)
);
```

### Application Configuration

**application.yml:**
```yaml
spring:
  application:
    name: Employee Management System
  datasource:
    url: jdbc:mysql://localhost:3306/employee_db
    username: root
    password: root
    driver-class-name: com.mysql.cj.jdbc.Driver
  jpa:
    hibernate:
      ddl-auto: update
    properties:
      hibernate:
        dialect: org.hibernate.dialect.MySQL8Dialect
        format_sql: true
    show-sql: true

server:
  port: 8080
```

---

## 🚀 Running the Application

### Option 1: Maven
```bash
cd SpringBootConnectWithDB
mvn clean install
mvn spring-boot:run
```

### Option 2: Java JAR
```bash
java -jar target/SpringBootConnectWithDB-0.0.1-SNAPSHOT.jar
```

**Application will start on:** `http://localhost:8080`

---

## 📡 REST API Endpoints

### 1. **CREATE** - Add New Employee
```
POST /api/employees
Content-Type: application/json

{
  "name": "John Doe",
  "email": "john@example.com",
  "phone": "9876543210",
  "position": "Senior Developer",
  "salary": 75000.00,
  "department": "Engineering"
}

Response: 201 Created
{
  "id": 1,
  "name": "John Doe",
  "email": "john@example.com",
  "phone": "9876543210",
  "position": "Senior Developer",
  "salary": 75000.00,
  "department": "Engineering"
}
```

### 2. **READ** - Get All Employees
```
GET /api/employees

Response: 200 OK
[
  {
    "id": 1,
    "name": "John Doe",
    "email": "john@example.com",
    ...
  }
]
```

### 3. **READ** - Get Employee by ID
```
GET /api/employees/{id}

Example: GET /api/employees/1

Response: 200 OK
{
  "id": 1,
  "name": "John Doe",
  "email": "john@example.com",
  ...
}
```

### 4. **UPDATE** - Update Employee
```
PUT /api/employees/{id}
Content-Type: application/json

Example: PUT /api/employees/1

{
  "name": "John Updated",
  "salary": 80000.00
}

Response: 200 OK
{
  "id": 1,
  "name": "John Updated",
  ...
}
```

### 5. **DELETE** - Delete Employee
```
DELETE /api/employees/{id}

Example: DELETE /api/employees/1

Response: 200 OK
"Employee deleted successfully"
```

### 6. **SEARCH** - Find by Email
```
GET /api/employees/search/email/{email}

Example: GET /api/employees/search/email/john@example.com

Response: 200 OK
{
  "id": 1,
  "name": "John Doe",
  ...
}
```

### 7. **SEARCH** - Find by Department
```
GET /api/employees/search/department/{department}

Example: GET /api/employees/search/department/Engineering

Response: 200 OK
[
  { "id": 1, "name": "John Doe", ... },
  { "id": 2, "name": "Jane Smith", ... }
]
```

### 8. **SEARCH** - Find by Position
```
GET /api/employees/search/position/{position}

Example: GET /api/employees/search/position/Senior Developer

Response: 200 OK
[...]
```

### 9. **SEARCH** - Search by Name (Partial Match)
```
GET /api/employees/search/name/{name}

Example: GET /api/employees/search/name/John

Response: 200 OK
[...]
```

### 10. **HEALTH CHECK**
```
GET /api/employees/health

Response: 200 OK
"Employee API is running"
```

---

## 💻 Testing with cURL

### Create Employee
```bash
curl -X POST http://localhost:8080/api/employees \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Alice Johnson",
    "email": "alice@example.com",
    "phone": "9988776655",
    "position": "Manager",
    "salary": 90000,
    "department": "HR"
  }'
```

### Get All Employees
```bash
curl http://localhost:8080/api/employees
```

### Get Employee by ID
```bash
curl http://localhost:8080/api/employees/1
```

### Update Employee
```bash
curl -X PUT http://localhost:8080/api/employees/1 \
  -H "Content-Type: application/json" \
  -d '{
    "salary": 95000
  }'
```

### Delete Employee
```bash
curl -X DELETE http://localhost:8080/api/employees/1
```

### Search by Department
```bash
curl http://localhost:8080/api/employees/search/department/Engineering
```

### Health Check
```bash
curl http://localhost:8080/api/employees/health
```

---

## 📊 Entity - Employee Class

```java
@Entity
@Table(name = "employees")
public class Employee {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "emp_name", nullable = false)
    private String name;
    
    @Column(name = "emp_email", unique = true, nullable = false)
    private String email;
    
    @Column(name = "emp_phone")
    private String phone;
    
    @Column(name = "emp_position")
    private String position;
    
    @Column(name = "emp_salary")
    private Double salary;
    
    @Column(name = "emp_department")
    private String department;
}
```

---

## 🔍 Service Layer

The `EmployeeService` interface defines all business logic:

- `createEmployee()` - Save new employee
- `getAllEmployees()` - Fetch all employees
- `getEmployeeById()` - Get single employee
- `updateEmployee()` - Modify employee
- `deleteEmployee()` - Remove employee
- `findByEmail()` - Search by email
- `findByDepartment()` - Search by department
- `findByPosition()` - Search by position
- `searchEmployeesByName()` - Search by name (case-insensitive, partial match)

---

## ⚙️ Configuration Details

### Hibernate Properties
```yaml
hibernate:
  ddl-auto: update          # Auto-create/update tables
  dialect: org.hibernate.dialect.MySQL8Dialect
  format_sql: true          # Format SQL for readability
  show-sql: true            # Log SQL queries
```

### Logging
```
org.hibernate.SQL: DEBUG    # Log SQL statements
BasicBinder: TRACE         # Log SQL parameters
```

---

## 🛠️ Error Handling

The API returns appropriate HTTP status codes:

- **201 Created** - Successful creation
- **200 OK** - Successful read/update/delete
- **400 Bad Request** - Invalid request data
- **404 Not Found** - Resource not found
- **500 Internal Server Error** - Server error

---

## 📝 Example Request/Response

**Request:**
```json
POST /api/employees
{
  "name": "Bob Smith",
  "email": "bob@example.com",
  "phone": "5555555555",
  "position": "Developer",
  "salary": 65000,
  "department": "IT"
}
```

**Response:**
```json
{
  "id": 2,
  "name": "Bob Smith",
  "email": "bob@example.com",
  "phone": "5555555555",
  "position": "Developer",
  "salary": 65000.0,
  "department": "IT"
}
```

---

## 🔐 Security Notes

- Add Spring Security for production
- Use environment variables for sensitive data
- Validate all input data
- Use HTTPS in production

---

## 📚 Technologies Used

| Technology | Version | Purpose |
|-----------|---------|---------|
| Spring Boot | 4.1.0 | Framework |
| Java | 17+ | Language |
| JPA | - | ORM |
| Hibernate | Latest | JPA Implementation |
| MySQL | 5.7+ | Database |
| Lombok | 1.18+ | Code Generation |
| Maven | 3.6+ | Build Tool |

---

## 🎓 Learn More

- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [Spring Data JPA](https://spring.io/projects/spring-data-jpa)
- [Hibernate Documentation](https://hibernate.org/)
- [MySQL Documentation](https://dev.mysql.com/doc/)

---

## ✨ Project Status

✅ **Complete** - Fully functional Employee CRUD application with MySQL integration

---

**Created by:** Copilot  
**Date:** July 22, 2026
