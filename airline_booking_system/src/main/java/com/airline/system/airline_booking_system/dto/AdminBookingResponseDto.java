package com.airline.system.airline_booking_system.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.airline.system.airline_booking_system.enums.BookingStatus;

import lombok.Data;

@Data
public class AdminBookingResponseDto {

    private Long bookingId;
    private Long userId;
    private Long flightId;
    private LocalDate bookingDate;
    private BookingStatus bookingStatus;
    private BigDecimal totalAmount;
}