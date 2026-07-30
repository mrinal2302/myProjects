package com.sf.db.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "employees")
@Data
@AllArgsConstructor
@NoArgsConstructor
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
