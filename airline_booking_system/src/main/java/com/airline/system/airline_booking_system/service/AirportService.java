package com.airline.system.airline_booking_system.service;
import java.util.List;

import com.airline.system.airline_booking_system.dto.AirportResponseDto;
import com.airline.system.airline_booking_system.dto.CreateAirportRequestDto;
import com.airline.system.airline_booking_system.dto.UpdateAirportRequestDto;

public interface AirportService {
	
	AirportResponseDto addAirport(CreateAirportRequestDto request);
	List<AirportResponseDto> getAllAirports();
	AirportResponseDto getAirportById(Long id);
	AirportResponseDto updateAirport(Long id, UpdateAirportRequestDto request);
	void deleteAirport(Long id);
}

