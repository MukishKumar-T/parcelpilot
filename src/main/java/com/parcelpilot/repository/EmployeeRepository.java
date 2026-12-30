package com.parcelpilot.repository;

import com.parcelpilot.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    boolean existsByEmpNoOrEmail(String empNo, String email);
}