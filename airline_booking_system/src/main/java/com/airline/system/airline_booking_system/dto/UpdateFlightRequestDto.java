package com.airline.system.airline_booking_system.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.airline.system.airline_booking_system.enums.FlightStatus;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateFlightRequestDto {
	
	@NotNull
	private Long aircraftId;
	
	@NotNull
	private Long sourceAirportId;
	
	@NotNull
	private Long destinationAirportId;
	
	@NotNull
	private LocalDateTime departureTime;
	
	@NotNull
	private LocalDateTime arrivalTime;
	
	@NotNull
	@DecimalMin(value = "1.00")
	private BigDecimal basePrice;
	
	@NotNull
	private FlightStatus status;
}
