package com.airline.system.airline_booking_system.dto;

import lombok.Data;

@Data
public class AirlineResponseDto {
	private Long airlineId;
	private String airlineName;
	private String airlineCode;
	private String country;
	private String email;
	private String logoUrl;
}
