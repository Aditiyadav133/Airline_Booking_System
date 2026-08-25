package com.airline.system.airline_booking_system.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import com.airline.system.airline_booking_system.enums.BookingStatus;

import lombok.Data;

@Data
public class BookingHistoryResponseDto {

    private Long bookingId;

    private BookingStatus bookingStatus;

    private BigDecimal totalAmount;

    private LocalDate bookingDate;

    private Long flightId;

    private String flightNumber;

    private String airlineName;

    private String sourceAirportName;

    private String sourceIataCode;

    private String destinationAirportName;

    private String destinationIataCode;

    private LocalDateTime departureTime;

    private LocalDateTime arrivalTime;
}