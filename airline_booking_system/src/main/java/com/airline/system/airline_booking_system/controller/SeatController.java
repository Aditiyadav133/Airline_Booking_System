package com.airline.system.airline_booking_system.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.airline.system.airline_booking_system.Security.CustomUserDetails;
import com.airline.system.airline_booking_system.dto.HoldSeatRequestDto;
import com.airline.system.airline_booking_system.dto.SeatResponseDto;
import com.airline.system.airline_booking_system.service.SeatService;
import com.airline.system.airline_booking_system.service_impl.SeatHoldService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class SeatController {

    private final SeatHoldService seatHoldService;
    private final SeatService seatService;
    
    @PostMapping("/seats/hold")
    public ResponseEntity<String> holdSeats(
            @Valid @RequestBody HoldSeatRequestDto request,
            Authentication authentication) {

        CustomUserDetails userDetails =
                (CustomUserDetails) authentication.getPrincipal();

        Long userId = userDetails.getUser().getUserId();

        seatHoldService.holdSeats(
                request.getFlightId(),
                request.getSeatIds(),
                userId
        );

        return ResponseEntity.ok(
                "Seats held successfully for 10 minutes"
        );
    }
    
    @GetMapping("/flights/{flightId}/seats")
    public ResponseEntity<List<SeatResponseDto>> getSeatsByFlight(
            @PathVariable Long flightId) {

        return ResponseEntity.ok(
                seatService.getSeatsByFlight(flightId)
        );
    }
}