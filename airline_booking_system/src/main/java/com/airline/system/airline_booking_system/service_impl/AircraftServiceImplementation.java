package com.airline.system.airline_booking_system.service_impl;

import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import com.airline.system.airline_booking_system.Repository.AircraftRepository;
import com.airline.system.airline_booking_system.Repository.AirlineRepository;
import com.airline.system.airline_booking_system.Repository.FlightRepository;
import com.airline.system.airline_booking_system.dto.AircraftResponseDto;
import com.airline.system.airline_booking_system.dto.CreateAircraftRequestDto;
import com.airline.system.airline_booking_system.dto.UpdateAircraftRequestDto;
import com.airline.system.airline_booking_system.entity.Aircraft;
import com.airline.system.airline_booking_system.entity.Airline;
import com.airline.system.airline_booking_system.exception.AircraftAlreadyExistsException;
import com.airline.system.airline_booking_system.exception.AircraftDeletionException;
import com.airline.system.airline_booking_system.exception.AircraftNotFoundException;
import com.airline.system.airline_booking_system.exception.AirlineNotFoundException;
import com.airline.system.airline_booking_system.service.AircraftService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AircraftServiceImplementation implements AircraftService {

	private final FlightRepository flightRepository;
    private final AircraftRepository aircraftRepository;
    private final AirlineRepository airlineRepository;
    private final ModelMapper modelMapper;

    @Override
    public AircraftResponseDto addAircraft(CreateAircraftRequestDto request) {
        if (aircraftRepository.existsByRegistrationNumber(request.getRegistrationNumber())) {
            throw new AircraftAlreadyExistsException("Aircraft already exists.");
        }
        Airline airline = airlineRepository.findById(request.getAirlineId())
                .orElseThrow(() -> new AirlineNotFoundException("Airline does not exist."));
        Aircraft aircraft = new Aircraft();
        aircraft.setRegistrationNumber(request.getRegistrationNumber());
        aircraft.setModel(request.getModel());
        aircraft.setCapacity(request.getCapacity());
        aircraft.setStatus(request.getStatus());
        aircraft.setAirline(airline);
        Aircraft savedAircraft = aircraftRepository.save(aircraft);
        return convertToDto(savedAircraft);
    }

    @Override
    public List<AircraftResponseDto> getAllAircraft() {
        return aircraftRepository.findAll()
                .stream()
                .map(this::convertToDto)
                .toList();
    }

    @Override
    public AircraftResponseDto getAircraftById(Long id) {
        Aircraft aircraft = aircraftRepository.findById(id)
                .orElseThrow(() -> new AircraftNotFoundException("Aircraft does not exist."));
        return convertToDto(aircraft);
    }

    @Override
    public AircraftResponseDto getAircraftByRegistrationNumber(String registrationNumber) {
        Aircraft aircraft = aircraftRepository.findByRegistrationNumber(registrationNumber)
                .orElseThrow(() -> new AircraftNotFoundException("Aircraft does not exist."));
        return convertToDto(aircraft);
    }

    @Override
    public AircraftResponseDto updateAircraft(Long id, UpdateAircraftRequestDto request) {
        Aircraft aircraft = aircraftRepository.findById(id)
                .orElseThrow(() -> new AircraftNotFoundException("Aircraft does not exist."));
        aircraft.setModel(request.getModel());
        aircraft.setCapacity(request.getCapacity());
        aircraft.setStatus(request.getStatus());
        Aircraft updatedAircraft = aircraftRepository.save(aircraft);
        return convertToDto(updatedAircraft);
    }

    @Override
    public void deleteAircraft(Long id) {

        // 1. Check aircraft exists
    	Aircraft aircraft=aircraftRepository.findById(id).orElseThrow(() -> new AircraftNotFoundException("aircraft does not exists"));
    	
        // 2. Check whether any flight is associated
    	if(flightRepository.existsByAircraftAircraftId(id)) throw new AircraftDeletionException("aircraft cannot be deleted beacuse flight is associated with it");
    	
        // 3. Reject if a flight exists

        // 4. Delete aircraft
    	aircraftRepository.delete(aircraft);
    }

    private AircraftResponseDto convertToDto(Aircraft aircraft) {
        AircraftResponseDto dto = modelMapper.map(aircraft, AircraftResponseDto.class);
        dto.setAirlineId(aircraft.getAirline().getAirlineId());
        dto.setAirlineName(aircraft.getAirline().getAirlineName());
        return dto;
    }
}