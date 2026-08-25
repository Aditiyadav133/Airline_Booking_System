
package com.airline.system.airline_booking_system.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.airline.system.airline_booking_system.dto.AircraftResponseDto;
import com.airline.system.airline_booking_system.dto.CreateAircraftRequestDto;
import com.airline.system.airline_booking_system.dto.UpdateAircraftRequestDto;
import com.airline.system.airline_booking_system.service.AircraftService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/aircraft")
public class AircraftController {

    private final AircraftService aircraftService;

    @PostMapping("/")
    public ResponseEntity<AircraftResponseDto> addAircraft(
            @Valid @RequestBody CreateAircraftRequestDto request) {

        return new ResponseEntity<>(
                aircraftService.addAircraft(request),
                HttpStatus.CREATED);
    }

    @GetMapping("/")
    public ResponseEntity<List<AircraftResponseDto>> getAllAircraft() {

        return ResponseEntity.ok(aircraftService.getAllAircraft());
    }

    @GetMapping("/{id}")
    public ResponseEntity<AircraftResponseDto> getAircraftById(
            @PathVariable Long id) {

        return ResponseEntity.ok(aircraftService.getAircraftById(id));
    }

    @GetMapping("/registration/{registrationNumber}")
    public ResponseEntity<AircraftResponseDto> getAircraftByRegistrationNumber(
            @PathVariable String registrationNumber) {

        return ResponseEntity.ok(
                aircraftService.getAircraftByRegistrationNumber(registrationNumber));
    }

    @PutMapping("/{id}")
    public ResponseEntity<AircraftResponseDto> updateAircraft(
            @PathVariable Long id,
            @Valid @RequestBody UpdateAircraftRequestDto request) {

        return ResponseEntity.ok(
                aircraftService.updateAircraft(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAircraft(
            @PathVariable Long id) {

        aircraftService.deleteAircraft(id);
        return ResponseEntity.noContent().build();
    }
}
