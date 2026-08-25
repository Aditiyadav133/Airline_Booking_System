package com.airline.system.airline_booking_system.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.airline.system.airline_booking_system.enums.FlightStatus;

import lombok.Data;

@Data
public class FlightSearchResponseDto {

    private Long flightId;
    private String flightNumber;

    private String airlineName;

    private String sourceAirportName;
    private String sourceIataCode;

    private String destinationAirportName;
    private String destinationIataCode;

    private LocalDateTime departureTime;
    private LocalDateTime arrivalTime;

    private BigDecimal basePrice;

    private FlightStatus status;

    private long availableSeats;
}