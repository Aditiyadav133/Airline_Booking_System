package com.airline.system.airline_booking_system.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.airline.system.airline_booking_system.dto.AircraftResponseDto;
import com.airline.system.airline_booking_system.dto.CreateAircraftRequestDto;
import com.airline.system.airline_booking_system.dto.UpdateAircraftRequestDto;

@Service
public interface AircraftService {
	AircraftResponseDto addAircraft(CreateAircraftRequestDto request);

	List<AircraftResponseDto> getAllAircraft();

	AircraftResponseDto getAircraftById(Long id);

	AircraftResponseDto getAircraftByRegistrationNumber(String registrationNumber);

	AircraftResponseDto updateAircraft(Long id, UpdateAircraftRequestDto request);

	void deleteAircraft(Long id);
}
