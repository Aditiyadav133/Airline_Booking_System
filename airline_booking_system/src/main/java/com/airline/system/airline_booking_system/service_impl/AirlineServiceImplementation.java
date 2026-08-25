package com.airline.system.airline_booking_system.service_impl;

import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import com.airline.system.airline_booking_system.Repository.AircraftRepository;
import com.airline.system.airline_booking_system.Repository.AirlineRepository;
import com.airline.system.airline_booking_system.Repository.FlightRepository;
import com.airline.system.airline_booking_system.dto.AirlineResponseDto;
import com.airline.system.airline_booking_system.dto.CreateAirlineRequestDto;
import com.airline.system.airline_booking_system.dto.UpdateAirlineRequestDto;
import com.airline.system.airline_booking_system.entity.Airline;
import com.airline.system.airline_booking_system.exception.AirlineAlreadyExistsException;
import com.airline.system.airline_booking_system.exception.AirlineDeletionException;
import com.airline.system.airline_booking_system.exception.AirlineNotFoundException;
import com.airline.system.airline_booking_system.service.AirlineService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AirlineServiceImplementation implements AirlineService{
	
	private final AirlineRepository airlineRepository;
	private final ModelMapper modelMapper;
	private final AircraftRepository aircraftRepository;
	private final FlightRepository flightRepository;
	
	@Override
	public AirlineResponseDto addAirline(CreateAirlineRequestDto request) {
		if(airlineRepository.existsByAirlineCode(request.getAirlineCode())) throw new AirlineAlreadyExistsException("Airline already exists");
		if(airlineRepository.existsByAirlineName(request.getAirlineName())) throw new AirlineAlreadyExistsException("same airline name already exists");
		if(airlineRepository.existsByEmail(request.getEmail())) throw new AirlineAlreadyExistsException("airline email already exists");
		Airline newAirline=airlineRepository.save(modelMapper.map(request, Airline.class));
		return modelMapper.map(newAirline, AirlineResponseDto.class);
	}
	
	@Override
	public List<AirlineResponseDto> getAllAirlines(){
		return airlineRepository.findAll()
	            .stream()
	            .map(airline -> modelMapper.map(airline, AirlineResponseDto.class))
	            .toList();
	}
	
	@Override
	public AirlineResponseDto getAirlineById(Long id) {
		Airline airline=airlineRepository.findById(id).orElseThrow(() -> new AirlineNotFoundException("airline does not exists"));
		return modelMapper.map(airline, AirlineResponseDto.class);
	}
	
	@Override
	public AirlineResponseDto getAirlineByCode(String airlineCode) {
		Airline airline=airlineRepository.findByAirlineCode(airlineCode).orElseThrow(() ->new AirlineNotFoundException("airline does noy exists"));
		return modelMapper.map(airline, AirlineResponseDto.class);	
	}
	
	@Override
	public AirlineResponseDto updateAirline(Long id, UpdateAirlineRequestDto request) {
		Airline airline=airlineRepository.findById(id).orElseThrow(() -> new AirlineNotFoundException("airline does not exists"));
		airline.setAirlineName(request.getAirlineName());
		airline.setCountry(request.getCountry());
		airline.setEmail(request.getEmail());
		airline.setLogoUrl(request.getLogoUrl());
		Airline updatedAirline=airlineRepository.save(airline);
		return modelMapper.map(updatedAirline, AirlineResponseDto.class);
	}
	
	@Override
	public void deleteAirline(Long id) {

	    // 1. Check airline exists
		Airline airline=airlineRepository.findById(id).orElseThrow(() -> new AirlineNotFoundException("airline does not exists"));
			
	    // 2. Check associated aircraft
		if(aircraftRepository.existsByAirlineAirlineId(id)) throw new AirlineDeletionException("airline canot be deleted because aircraft is associated with it");
		
	    // 3. Check associated flights
		if(flightRepository.existsByAirlineAirlineId(id)) throw new AirlineDeletionException("airline canot be deleted because flight is associated with it");
		
	    // 4. Delete
		airlineRepository.deleteById(id);
	}
}
