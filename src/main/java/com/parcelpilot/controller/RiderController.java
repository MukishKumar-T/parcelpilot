package com.parcelpilot.controller;

import com.parcelpilot.dto.Dtos.*;
import com.parcelpilot.service.RiderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/riders")
@RequiredArgsConstructor
public class RiderController {
    private final RiderService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EmployeeView create(@Valid @RequestBody CreateRider r) { return service.create(r); }
}