package com.parcelpilot.service;

import com.parcelpilot.dto.Dtos.*;
import com.parcelpilot.entity.*;
import com.parcelpilot.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;

@Service
@RequiredArgsConstructor
@Transactional
public class EmployeeService {
    private final EmployeeRepository employees;
    private final FacilityRepository facilities;
    private final PasswordEncoder encoder;

    public EmployeeView create(CreateEmployee r) {
        if (employees.existsByEmpNoOrEmail(r.empNo(), r.email()))
            throw new ResponseStatusException(CONFLICT, "empNo or email already used");
        Employee e = new Employee();
        e.setEmpNo(r.empNo());
        e.setName(r.name());
        e.setPassword(encoder.encode(r.password()));
        e.setEmail(r.email());
        e.setPhone(r.phone());
        e.setRole(r.role());
        e.setFacility(facilities.findById(r.facilityId())
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Facility not found")));
        return EmployeeView.of(employees.save(e));
    }
}