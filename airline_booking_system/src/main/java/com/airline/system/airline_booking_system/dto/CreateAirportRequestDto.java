package com.airline.system.airline_booking_system.dto;


import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class CreateAirportRequestDto {
	@NotBlank
	private String airportName;
	@NotBlank
	private String city;
	@NotBlank
	private String state;
	@NotBlank
	private String country;
	@NotBlank
	@Pattern(regexp = "^[A-Z]{3}$")
	private String iataCode;
	@NotNull
	@Min(1)
	private Integer terminalCount;
}
