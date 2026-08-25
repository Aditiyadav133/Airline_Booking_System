package com.airline.system.airline_booking_system.controller;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.airline.system.airline_booking_system.Security.CustomUserDetails;
import com.airline.system.airline_booking_system.dto.AdminBookingResponseDto;
import com.airline.system.airline_booking_system.dto.BookingHistoryResponseDto;
import com.airline.system.airline_booking_system.enums.BookingStatus;
import com.airline.system.airline_booking_system.service.BookingService;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin")
public class AdminController {
	
	private final BookingService bookingService;
	
	@GetMapping("/bookings")
	public ResponseEntity<Page<AdminBookingResponseDto>> getAllBookings(
	        @RequestParam(required = false) BookingStatus status,
	        @RequestParam(required = false) Long flightId,
	        @RequestParam(required = false) Long userId,
	        @RequestParam(defaultValue = "0") int page,
	        @RequestParam(defaultValue = "10") int size,
	        @RequestParam(defaultValue = "bookingDate") String sortBy,
	        @RequestParam(defaultValue = "desc") String direction) {
	    Sort.Direction sortDirection =Sort.Direction.fromString(direction);
	    Pageable pageable =PageRequest.of(page,size,Sort.by(sortDirection, sortBy));
	    Page<AdminBookingResponseDto> response =bookingService.getAllBookingsForAdmin(status,flightId,userId,pageable);
	    return ResponseEntity.ok(response);
	}
	
	@DeleteMapping("/bookings/{bookingId}")
	public ResponseEntity<Void> cancelBooking(@PathVariable Long bookingId) {

	    bookingService.cancelBookingByAdmin(bookingId);

	    return ResponseEntity.noContent().build();
	}
}
