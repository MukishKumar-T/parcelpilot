package com.parcelpilot.repository;

import com.parcelpilot.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface ParcelRepository extends JpaRepository<Parcel, Long> {
    Optional<Parcel> findByTrackingNo(String trackingNo);
    List<Parcel> findByCurrentFacilityId(Long facilityId);
}