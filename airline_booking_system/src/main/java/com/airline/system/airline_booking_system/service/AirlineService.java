package com.airline.system.airline_booking_system.service;

import java.util.List;

import com.airline.system.airline_booking_system.dto.AirlineResponseDto;
import com.airline.system.airline_booking_system.dto.CreateAirlineRequestDto;
import com.airline.system.airline_booking_system.dto.UpdateAirlineRequestDto;

public interface AirlineService {
	AirlineResponseDto addAirline(CreateAirlineRequestDto request);

	List<AirlineResponseDto> getAllAirlines();

	AirlineResponseDto getAirlineById(Long id);

	AirlineResponseDto getAirlineByCode(String airlineCode);

	AirlineResponseDto updateAirline(Long id, UpdateAirlineRequestDto request);

	void deleteAirline(Long id);
}
