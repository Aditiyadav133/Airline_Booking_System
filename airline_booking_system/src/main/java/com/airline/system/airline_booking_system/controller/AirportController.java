package com.airline.system.airline_booking_system.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.airline.system.airline_booking_system.dto.AirportResponseDto;
import com.airline.system.airline_booking_system.dto.CreateAirportRequestDto;
import com.airline.system.airline_booking_system.dto.UpdateAirportRequestDto;
import com.airline.system.airline_booking_system.service.AirportService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/airports")
public class AirportController {
	private final AirportService airportService;
	
	@PostMapping("/")
	public ResponseEntity<AirportResponseDto> createAirport(@Valid @RequestBody CreateAirportRequestDto request){
		return new ResponseEntity<>(airportService.addAirport(request),HttpStatus.CREATED);
	}
	
	@GetMapping("/")
	public ResponseEntity<List<AirportResponseDto>> getAllAirports(){
		return new ResponseEntity<>(airportService.getAllAirports(),HttpStatus.OK);
	}
	
	@GetMapping("/{id}")
	public ResponseEntity<AirportResponseDto> getAirportById(@PathVariable Long id){
		return new ResponseEntity<>(airportService.getAirportById(id),HttpStatus.OK);
	}
	
	@PutMapping("/{id}")
	public ResponseEntity<AirportResponseDto> updateAirportById(@PathVariable Long id,@Valid @RequestBody UpdateAirportRequestDto request){
		return new ResponseEntity<>(airportService.updateAirport(id, request),HttpStatus.OK);
	}
	
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteAirportById(@PathVariable Long id){
		airportService.deleteAirport(id);
		return ResponseEntity.noContent().build();
	}
}
