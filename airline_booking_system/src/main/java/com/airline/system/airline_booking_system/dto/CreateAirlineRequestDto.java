package com.airline.system.airline_booking_system.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class CreateAirlineRequestDto {
	
	@NotBlank
	private String airlineName;
	@NotBlank
	@Pattern(
		    regexp = "^[A-Z]{2}$",
		    message = "Airline code must consist of exactly 2 uppercase letters"
		)
	private String airlineCode;
	@NotBlank
	private String country;
	@Email
	@NotBlank
	private String email;
	
	private String logoUrl;
}
