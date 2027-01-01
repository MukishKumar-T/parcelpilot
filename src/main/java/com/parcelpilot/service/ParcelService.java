package com.parcelpilot.service;

import com.parcelpilot.dto.Dtos.*;
import com.parcelpilot.entity.*;
import com.parcelpilot.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.*;
import static com.parcelpilot.entity.ParcelStatus.*;
import static org.springframework.http.HttpStatus.*;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class ParcelService {
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final Map<ParcelStatus, Set<ParcelStatus>> NEXT = Map.of(
            BOOKED, Set.of(IN_TRANSIT),
            IN_TRANSIT, Set.of(IN_TRANSIT, OUT_FOR_DELIVERY, RETURNED),
            OUT_FOR_DELIVERY, Set.of(IN_TRANSIT, RETURNED));

    private final ParcelRepository parcels;
    private final ParcelEventRepository events;
    private final FacilityRepository facilities;
    private final EmployeeRepository employees;
    private final PasswordEncoder encoder;

    public ParcelView book(BookParcel r, Long employeeId) {
        Parcel p = new Parcel();
        p.setTrackingNo("PP" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase());
        var s = r.sender();
        p.setSenderName(s.name());
        p.setSenderPhone(s.phone());
        p.setSenderAddress(s.address());
        p.setSenderPincode(s.pincode());
        var to = r.receiver();
        p.setReceiverName(to.name());
        p.setReceiverPhone(to.phone());
        p.setReceiverAddress(to.address());
        p.setReceiverPincode(to.pincode());
        p.setCurrentFacility(facility(r.facilityId()));
        parcels.save(p);
        record(p, employee(employeeId));               // changed
        return ParcelView.of(p);
    }

    public ParcelView updateStatus(String trackingNo, UpdateStatus r, Long employeeId) {
        Parcel p = parcel(trackingNo);
        Employee employee = employee(employeeId);
        checkFacility(p, employee);
        if (!NEXT.getOrDefault(p.getCurrentStatus(), Set.of()).contains(r.status()))
            throw new ResponseStatusException(CONFLICT, p.getCurrentStatus() + " cannot become " + r.status());
        p.setCurrentStatus(r.status());
        p.setCurrentFacility(facility(r.facilityId()));
        if (r.status() == OUT_FOR_DELIVERY) {
            String otp = "%06d".formatted(RANDOM.nextInt(1_000_000));
            p.setDeliveryOtpHash(encoder.encode(otp));
            log.info("OTP for {}: {}", trackingNo, otp);
        }
        record(p, employee);               // changed
        return ParcelView.of(p);
    }

    public ParcelView deliver(String trackingNo, Deliver r, Long employeeId) {
        Parcel p = parcel(trackingNo);
        Employee rider = employee(employeeId);         // changed
        if (rider.getRole() != Role.RIDER)
            throw new ResponseStatusException(FORBIDDEN, "Only a rider can deliver");
        checkFacility(p, rider);
        if (p.getCurrentStatus() != OUT_FOR_DELIVERY)
            throw new ResponseStatusException(CONFLICT, "Parcel is not out for delivery");
        if (!encoder.matches(r.otp(), p.getDeliveryOtpHash()))
            throw new ResponseStatusException(BAD_REQUEST, "Wrong OTP");
        p.setCurrentStatus(DELIVERED);
        p.setDeliveryOtpHash(null);
        record(p, rider);
        return ParcelView.of(p);
    }

    @Transactional(readOnly = true)
    public List<EventView> track(String trackingNo) {
        return events.findByParcelIdOrderByEventTimeAsc(parcel(trackingNo).getId())
                .stream().map(EventView::of).toList();
    }

    private void record(Parcel p, Employee by) {
        ParcelEvent e = new ParcelEvent();
        e.setParcel(p);
        e.setStatus(p.getCurrentStatus());
        e.setEventTime(Instant.now());
        e.setFacility(p.getCurrentFacility());
        e.setEmployee(by);
        events.save(e);
    }

    private Parcel parcel(String trackingNo) {
        return parcels.findByTrackingNo(trackingNo)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Parcel not found"));
    }

    private Facility facility(Long id) {
        return facilities.findById(id)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Facility not found"));
    }

    private Employee employee(Long id) {
        return employees.findById(id)
                .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Employee not found"));
    }

    private void checkFacility(Parcel p, Employee e){
        if(e.getRole() == Role.ADMIN) return;

        if(e.getFacility() == null || !e.getFacility().getId().equals(p.getCurrentFacility().getId())){
            throw new ResponseStatusException(FORBIDDEN, "Parcel is not at your facility");
        }
    }
}