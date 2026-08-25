package com.airline.system.airline_booking_system.dto;

import lombok.Data;

@Data
public class UpdateAirportRequestDto {
	private String airportName;
	private String city;
	private String state;
	private String country;
	private Integer terminalCount;
}
