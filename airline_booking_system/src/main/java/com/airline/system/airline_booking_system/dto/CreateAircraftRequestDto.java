package com.airline.system.airline_booking_system.dto;

import com.airline.system.airline_booking_system.enums.AircraftStatus;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateAircraftRequestDto {
	
	@NotBlank
	private String registrationNumber;
	@NotBlank
	private String model;
	@NotNull
	@Min(1)
	private Integer capacity;
	@NotNull
	private AircraftStatus status;
	@NotNull
	private Long airlineId;
}
