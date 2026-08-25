package com.airline.system.airline_booking_system.service;

import java.time.LocalDate;
import java.util.List;

import com.airline.system.airline_booking_system.dto.CreateFlightRequestDto;
import com.airline.system.airline_booking_system.dto.FlightResponseDto;
import com.airline.system.airline_booking_system.dto.FlightSearchResponseDto;
import com.airline.system.airline_booking_system.dto.UpdateFlightRequestDto;

public interface FlightService {

    FlightResponseDto addFlight(CreateFlightRequestDto request);

    List<FlightResponseDto> getAllFlights();

    FlightResponseDto getFlightById(Long id);

    FlightResponseDto getFlightByFlightNumber(String flightNumber);

    FlightResponseDto updateFlight(Long id, UpdateFlightRequestDto request);

    void deleteFlight(Long id);

	List<FlightSearchResponseDto> searchFlights(String sourceAirportCode, String destinationAirportCode,LocalDate departureDate);

	public void cancelFlight(Long flightId);

}