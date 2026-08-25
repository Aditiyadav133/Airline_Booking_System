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

import com.airline.system.airline_booking_system.dto.AirlineResponseDto;
import com.airline.system.airline_booking_system.dto.CreateAirlineRequestDto;
import com.airline.system.airline_booking_system.dto.UpdateAirlineRequestDto;
import com.airline.system.airline_booking_system.service.AirlineService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/airlines")
public class AirlineController {
	
	private final AirlineService airlineService;
	
	@PostMapping("/")
	public ResponseEntity<AirlineResponseDto> createAirline(@Valid @RequestBody CreateAirlineRequestDto request){
		return new ResponseEntity<>(airlineService.addAirline(request),HttpStatus.CREATED);
	}
	
	@GetMapping("/")
	public ResponseEntity<List<AirlineResponseDto>> getAllAirline(){
		return new ResponseEntity<>(airlineService.getAllAirlines(),HttpStatus.OK);
	}
	
	@GetMapping("/{id}")
	public ResponseEntity<AirlineResponseDto> getAirlineById(@PathVariable Long id){
		return new ResponseEntity<>(airlineService.getAirlineById(id),HttpStatus.OK);
	}
	
	@GetMapping("code/{code}")
	public ResponseEntity<AirlineResponseDto> getAirlineByCode(@PathVariable String code){
		return new ResponseEntity<>(airlineService.getAirlineByCode(code),HttpStatus.OK);
	}
	
	@PutMapping("/{id}")
	public ResponseEntity<AirlineResponseDto> updateAirline(@PathVariable Long id,@Valid @RequestBody UpdateAirlineRequestDto request){
		return new ResponseEntity<>(airlineService.updateAirline(id, request),HttpStatus.OK);
	}
	
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteAirline(@PathVariable Long id){
		airlineService.deleteAirline(id);
		return new ResponseEntity<>(HttpStatus.NO_CONTENT);
	}
}
