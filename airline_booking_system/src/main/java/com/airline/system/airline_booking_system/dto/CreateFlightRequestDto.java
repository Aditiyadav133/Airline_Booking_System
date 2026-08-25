package com.airline.system.airline_booking_system.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateFlightRequestDto {
	
	@NotBlank
	private String flightNumber;
	
	@NotNull
	private Long airlineId;
	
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
	
}
