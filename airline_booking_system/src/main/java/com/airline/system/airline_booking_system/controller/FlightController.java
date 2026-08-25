package com.airline.system.airline_booking_system.controller;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.airline.system.airline_booking_system.dto.CreateFlightRequestDto;
import com.airline.system.airline_booking_system.dto.FlightRequestDto;
import com.airline.system.airline_booking_system.dto.FlightResponseDto;
import com.airline.system.airline_booking_system.dto.FlightSearchResponseDto;
import com.airline.system.airline_booking_system.dto.UpdateFlightRequestDto;
import com.airline.system.airline_booking_system.service.FlightService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/flights")
@RequiredArgsConstructor
public class FlightController {

    private final FlightService flightService;

    @PostMapping("/")
    public ResponseEntity<FlightResponseDto> createFlight(@Valid @RequestBody CreateFlightRequestDto request) {
        return new ResponseEntity<>(flightService.addFlight(request),HttpStatus.CREATED);
    }

    @GetMapping("/")
    public ResponseEntity<List<FlightResponseDto>> getAllFlights() {
        return ResponseEntity.ok(flightService.getAllFlights());
    }

    @GetMapping("/{id}")
    public ResponseEntity<FlightResponseDto> getFlightById(@PathVariable Long id) {
        return ResponseEntity.ok(flightService.getFlightById(id));
    }

    @GetMapping("/number/{flightNumber}")
    public ResponseEntity<FlightResponseDto> getFlightByFlightNumber(@PathVariable String flightNumber) {
        return ResponseEntity.ok(flightService.getFlightByFlightNumber(flightNumber));
    }

    @PutMapping("/{id}")
    public ResponseEntity<FlightResponseDto> updateFlight(@PathVariable Long id,@Valid @RequestBody UpdateFlightRequestDto request) {
        return ResponseEntity.ok(flightService.updateFlight(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFlight(@PathVariable Long id) {
        flightService.deleteFlight(id);
        return ResponseEntity.noContent().build();
    }
    
    @GetMapping("/search")
    public ResponseEntity<List<FlightSearchResponseDto>> searchFlights(@Valid @ModelAttribute FlightRequestDto request) {
        return ResponseEntity.ok(flightService.searchFlights(request.getSourceAirportCode(),request.getDestinationAirportCode(),request.getDepartureDate())
        );
    }
    
    @PatchMapping("/{id}/cancel")
    public ResponseEntity<Void> cancelFlight(@PathVariable Long id) {
        flightService.cancelFlight(id);
        return ResponseEntity.noContent().build();
    }
}