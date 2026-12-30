package com.parcelpilot.controller;

import com.parcelpilot.dto.Dtos.*;
import com.parcelpilot.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/facilities")
@RequiredArgsConstructor
public class FacilityController {
    private final FacilityService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FacilityView create(@Valid @RequestBody CreateFacility r) { return service.create(r); }
}