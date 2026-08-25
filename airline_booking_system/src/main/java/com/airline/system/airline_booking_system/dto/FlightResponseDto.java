package com.airline.system.airline_booking_system.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.airline.system.airline_booking_system.enums.FlightStatus;

import lombok.Data;

@Data
public class FlightResponseDto {
	private Long flightId;
	private String flightNumber;

	private Long airlineId;
	private String airlineName;

	private Long aircraftId;
	private String registrationNumber;
	private String aircraftModel;
	
	private Long sourceAirportId;
	private String sourceAirportName;
	private String sourceIataCode;
	
	private Long destinationAirportId;
	private String destinationAirportName;
	private String destinationIataCode;

	private LocalDateTime departureTime;
	private LocalDateTime arrivalTime;

	private BigDecimal basePrice;
	private FlightStatus status;
}
