package com.airline.system.airline_booking_system.dto;

import com.airline.system.airline_booking_system.enums.AircraftStatus;

import lombok.Data;

@Data
public class AircraftResponseDto {
	
	private Long aircraftId;
	private String registrationNumber;
	private String model;
	private Integer capacity;
	private AircraftStatus status;
	private Long airlineId;
	private String airlineName;
	
}
