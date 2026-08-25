package com.airline.system.airline_booking_system.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AirportResponseDto {
	private Long id;
	private String airportName;
	private String city;
	private String state;
	private String country;
	private String iataCode;
	private Integer terminalCount;
}
