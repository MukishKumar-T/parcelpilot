package com.parcelpilot.repository;

import com.parcelpilot.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    boolean existsByEmpNoOrEmail(String empNo, String email);
    Optional<Employee> findByEmpNo(String empNo);
}