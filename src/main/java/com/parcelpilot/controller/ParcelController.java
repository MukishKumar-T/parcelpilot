package com.parcelpilot.controller;

import com.parcelpilot.dto.Dtos.*;
import com.parcelpilot.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/parcels")
@RequiredArgsConstructor
public class ParcelController {
    private final ParcelService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ParcelView book(@Valid @RequestBody BookParcel r) { return service.book(r); }

    @PatchMapping("/{trackingNo}/status")
    public ParcelView update(@PathVariable String trackingNo, @Valid @RequestBody UpdateStatus r) {
        return service.updateStatus(trackingNo, r);
    }

    @PostMapping("/{trackingNo}/deliver")
    public ParcelView deliver(@PathVariable String trackingNo, @Valid @RequestBody Deliver r) {
        return service.deliver(trackingNo, r);
    }

    @GetMapping("/{trackingNo}/events")
    public List<EventView> track(@PathVariable String trackingNo) { return service.track(trackingNo); }
}