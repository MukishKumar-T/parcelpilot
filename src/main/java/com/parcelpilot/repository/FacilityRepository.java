package com.parcelpilot.repository;

import com.parcelpilot.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FacilityRepository extends JpaRepository<Facility, Long> {
    boolean existsByFacilityNo(String facilityNo);
}