package com.parcelpilot.controller;

import com.parcelpilot.dto.Dtos.*;
import com.parcelpilot.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;

@RestController
@RequestMapping("/api/parcels")
@RequiredArgsConstructor
public class ParcelController {
    private final ParcelService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ParcelView book(@Valid @RequestBody BookParcel r, @AuthenticationPrincipal Jwt jwt) {
        return service.book(r, Long.valueOf(jwt.getSubject()));
    }

    @PatchMapping("/{trackingNo}/status")
    public ParcelView update(@PathVariable String trackingNo, @Valid @RequestBody UpdateStatus r,
                             @AuthenticationPrincipal Jwt jwt) {
        return service.updateStatus(trackingNo, r, Long.valueOf(jwt.getSubject()));
    }

    @PostMapping("/{trackingNo}/deliver")
    public ParcelView deliver(@PathVariable String trackingNo, @Valid @RequestBody Deliver r,
                              @AuthenticationPrincipal Jwt jwt) {
        return service.deliver(trackingNo, r, Long.valueOf(jwt.getSubject()));
    }

    @GetMapping("/{trackingNo}/events")
    public List<EventView> track(@PathVariable String trackingNo) { return service.track(trackingNo); }
}