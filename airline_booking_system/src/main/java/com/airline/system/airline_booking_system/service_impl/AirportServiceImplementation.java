package com.airline.system.airline_booking_system.service_impl;

import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import com.airline.system.airline_booking_system.Repository.AirportRepository;
import com.airline.system.airline_booking_system.Repository.FlightRepository;
import com.airline.system.airline_booking_system.dto.AirportResponseDto;
import com.airline.system.airline_booking_system.dto.CreateAirportRequestDto;
import com.airline.system.airline_booking_system.dto.UpdateAirportRequestDto;
import com.airline.system.airline_booking_system.entity.Airport;
import com.airline.system.airline_booking_system.exception.AirportAlreadyExistsException;
import com.airline.system.airline_booking_system.exception.AirportDeletionException;
import com.airline.system.airline_booking_system.exception.AirportNotFoundException;
import com.airline.system.airline_booking_system.service.AirportService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AirportServiceImplementation implements AirportService{
	
	private final AirportRepository airportRepository;
	private final ModelMapper modelMapper;
	private final FlightRepository flightRepository;
	
	@Override
	public AirportResponseDto addAirport(CreateAirportRequestDto request) {
		boolean ifAirportExists=airportRepository.existsByIataCode(request.getIataCode());
		if(ifAirportExists) throw new AirportAlreadyExistsException("airport already exception");
		Airport newAirport=new Airport();
		newAirport.setAirportName(request.getAirportName());
		newAirport.setCity(request.getCity());
		newAirport.setCountry(request.getCountry());
		newAirport.setIataCode(request.getIataCode());
		newAirport.setState(request.getState());
		newAirport.setTerminalCount(request.getTerminalCount());
		Airport savedAirport=airportRepository.save(newAirport);
		return createAirportResponse(savedAirport);
	}

	@Override
	public List<AirportResponseDto> getAllAirports() {
		 return airportRepository.findAll()
		            .stream()
		            .map(airport -> modelMapper.map(airport, AirportResponseDto.class))
		            .toList();
	}

	@Override
	public AirportResponseDto getAirportById(Long id) {
		Airport airport=airportRepository.findById(id).orElseThrow(() -> new AirportNotFoundException("airport does not exists"));
		return modelMapper.map(airport, AirportResponseDto.class);
	}

	@Override
	public AirportResponseDto updateAirport(Long id, UpdateAirportRequestDto request){
		Airport airport=airportRepository.findById(id).orElseThrow(() -> new AirportNotFoundException("airport does not exists"));
		airport.setAirportName(request.getAirportName());
		airport.setCity(request.getCity());
		airport.setState(request.getState());
		airport.setCountry(request.getCountry());
		airport.setTerminalCount(request.getTerminalCount());
		airportRepository.save(airport);
		return modelMapper.map(airport, AirportResponseDto.class);
	}

	@Override
	public void deleteAirport(Long id) {
		Airport airport = airportRepository.findById(id)
		        .orElseThrow(() ->
		            new AirportNotFoundException("Airport does not exist"));
		if(flightRepository.existsBySourceAirportAirportId(id)) throw new AirportDeletionException("\"Airport cannot be deleted because it is used as a source airport by a flight\"");
		if(flightRepository.existsByDestinationAirportAirportId(id)) throw new AirportDeletionException("Airport cannot be deleted because it is used as a destination airport by a flight");
		airportRepository.delete(airport);
	}
	
	public AirportResponseDto createAirportResponse(Airport airport) {
		AirportResponseDto response=new AirportResponseDto();
		response.setAirportName(airport.getAirportName());
		response.setCity(airport.getCity());
		response.setCountry(airport.getCountry());
		response.setIataCode(airport.getIataCode());
		response.setState(airport.getState());
		response.setTerminalCount(airport.getTerminalCount());
		return response;
	}
}
