package com.airline.system.airline_booking_system.dto;


import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.airline.system.airline_booking_system.enums.BookingStatus;

import lombok.Data;

@Data
public class BookingResponseDto {

    private Long bookingId;
    private Long userId;
    private Long flightId;
    private LocalDate bookingDate;
    private BookingStatus bookingStatus;
    private BigDecimal totalAmount;
    private List<BookingSeatResponseDto> bookingSeats;
}