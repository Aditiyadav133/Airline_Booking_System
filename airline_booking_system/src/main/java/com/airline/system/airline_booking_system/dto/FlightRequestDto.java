package com.airline.system.airline_booking_system.dto;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class FlightRequestDto {
	
	@NotBlank
	@Pattern(regexp = "^[A-Z]{3}$")
	private String sourceAirportCode;
	@NotBlank
	@Pattern(regexp = "^[A-Z]{3}$")
	private String destinationAirportCode;
	  @NotNull
	  @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
	  private LocalDate departureDate;
}
