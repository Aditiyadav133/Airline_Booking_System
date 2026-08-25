package com.airline.system.airline_booking_system.controller;

import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.airline.system.airline_booking_system.Security.CustomUserDetails;
import com.airline.system.airline_booking_system.dto.BookingDetailsResponseDto;
import com.airline.system.airline_booking_system.dto.BookingHistoryResponseDto;
import com.airline.system.airline_booking_system.dto.BookingResponseDto;
import com.airline.system.airline_booking_system.dto.CreateBookingRequestDto;
import com.airline.system.airline_booking_system.dto.PassengerRequestDto;
import com.airline.system.airline_booking_system.service.BookingService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    @PostMapping("/")
    public ResponseEntity<BookingResponseDto> createBooking(@Valid @RequestBody CreateBookingRequestDto request,Authentication authentication) {

        CustomUserDetails userDetails =(CustomUserDetails) authentication.getPrincipal();

        Long userId =userDetails.getUser().getUserId();

        return ResponseEntity.ok(bookingService.createBooking(request,userId));
    }
    
    @PostMapping("/{bookingId}/confirm")
    public ResponseEntity<BookingResponseDto> confirmBooking(@PathVariable Long bookingId,Authentication authentication) {

        CustomUserDetails userDetails =(CustomUserDetails) authentication.getPrincipal();

        Long userId =userDetails.getUser().getUserId();

        return ResponseEntity.ok(bookingService.confirmBooking(bookingId,userId));
    }
    
    @PostMapping("/{bookingId}/passengers")
    public ResponseEntity<?> addPassengerDetails(
            @PathVariable Long bookingId,
            @Valid @RequestBody List<PassengerRequestDto> requests,
            Authentication authentication) {
    	
    	CustomUserDetails userDetails =
                (CustomUserDetails) authentication.getPrincipal();

        Long userId =
                userDetails.getUser().getUserId();
        // get userId
        // call service
        
        bookingService.addPassengerDetails(
                bookingId,
                requests,
                userId
        );

        return ResponseEntity.ok("Passenger details added successfully");
    }
    
    @GetMapping("/{bookingId}")
    public ResponseEntity<BookingDetailsResponseDto> getBookingDetails(@PathVariable Long bookingId,Authentication authentication) {

        CustomUserDetails userDetails =(CustomUserDetails) authentication.getPrincipal();

        Long userId =userDetails.getUser().getUserId();

        boolean isAdmin = authentication.getAuthorities().stream().anyMatch(authority ->authority.getAuthority().equals("ROLE_ADMIN"));

        return ResponseEntity.ok(
                bookingService.getBookingDetails(
                        bookingId,
                        userId,
                        isAdmin
                )
        );
    }
    
    @GetMapping("/my")
    public ResponseEntity<Page<BookingHistoryResponseDto>> getMyBookings(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "bookingDate") String sortBy,
            @RequestParam(defaultValue = "desc") String direction,
            Authentication authentication) {
        CustomUserDetails userDetails =(CustomUserDetails) authentication.getPrincipal();
        Long userId = userDetails.getUser().getUserId();
        Sort.Direction sortDirection =Sort.Direction.fromString(direction);
        Pageable pageable =PageRequest.of(page,size,Sort.by(sortDirection, sortBy));
        Page<BookingHistoryResponseDto> response =bookingService.getMyBookings(userId, pageable);
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/{bookingId}/cancel")
    public ResponseEntity<Void> cancelBooking(
            @PathVariable Long bookingId,
            Authentication authentication) {

        CustomUserDetails userDetails =
                (CustomUserDetails) authentication.getPrincipal();

        Long userId = userDetails.getUser().getUserId();

        bookingService.cancelBooking(bookingId, userId);

        return ResponseEntity.noContent().build();
    }
}