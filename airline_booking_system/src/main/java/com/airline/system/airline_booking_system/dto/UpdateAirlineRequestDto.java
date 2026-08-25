package com.airline.system.airline_booking_system.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UpdateAirlineRequestDto {
	@NotBlank
	private String airlineName;
	@NotBlank
	private String country;
	@Email
	@NotBlank
	private String email;
	private String logoUrl;
}
