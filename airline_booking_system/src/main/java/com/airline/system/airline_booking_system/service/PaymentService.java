package com.airline.system.airline_booking_system.service;

import com.airline.system.airline_booking_system.dto.CreatePaymentOrderResponseDto;
import com.airline.system.airline_booking_system.dto.VerifyPaymentRequestDto;

public interface PaymentService {

    CreatePaymentOrderResponseDto createPaymentOrder(Long bookingId,Long userId);

    void verifyPayment(Long bookingId,Long userId,VerifyPaymentRequestDto request);
}