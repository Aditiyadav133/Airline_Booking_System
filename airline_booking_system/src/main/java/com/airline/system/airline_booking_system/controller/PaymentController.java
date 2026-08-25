package com.airline.system.airline_booking_system.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.airline.system.airline_booking_system.Security.CustomUserDetails;
import com.airline.system.airline_booking_system.dto.CreatePaymentOrderResponseDto;
import com.airline.system.airline_booking_system.dto.VerifyPaymentRequestDto;
import com.airline.system.airline_booking_system.service.PaymentService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/bookings/{bookingId}/order")
    public ResponseEntity<CreatePaymentOrderResponseDto> createPaymentOrder(
            @PathVariable Long bookingId,
            Authentication authentication) {

        CustomUserDetails userDetails =
                (CustomUserDetails) authentication.getPrincipal();

        Long userId =
                userDetails.getUser().getUserId();

        CreatePaymentOrderResponseDto response =
                paymentService.createPaymentOrder(
                        bookingId,
                        userId
                );

        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/bookings/{bookingId}/verify")
    public ResponseEntity<Void> verifyPayment(
            @PathVariable Long bookingId,
            @Valid @RequestBody VerifyPaymentRequestDto request,
            Authentication authentication) {

    	CustomUserDetails userDetails =
                (CustomUserDetails) authentication.getPrincipal();

        Long userId =
                userDetails.getUser().getUserId();


        paymentService.verifyPayment(
                bookingId,
                userId,
                request
        );

        return ResponseEntity.ok().build();
    }
}