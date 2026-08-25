package com.airline.system.airline_booking_system.service_impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.airline.system.airline_booking_system.Repository.FlightRepository;
import com.airline.system.airline_booking_system.Repository.SeatRepository;
import com.airline.system.airline_booking_system.dto.SeatResponseDto;
import com.airline.system.airline_booking_system.entity.Flight;
import com.airline.system.airline_booking_system.entity.Seat;
import com.airline.system.airline_booking_system.enums.SeatStatus;
import com.airline.system.airline_booking_system.exception.FlightNotFoundException;
import com.airline.system.airline_booking_system.service.SeatService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SeatServiceImplementation implements SeatService {

    private static final int SEATS_PER_ROW = 6;

    private final SeatRepository seatRepository;
    
    private final FlightRepository flightRepository;
    
    @Override
    public void generateSeatsForFlight(Flight flight) {
    	
    	int capacity=flight.getAircraft().getCapacity();
    	if (capacity % SEATS_PER_ROW != 0) {
    	    throw new IllegalStateException(
    	        "Aircraft capacity must be divisible by " + SEATS_PER_ROW);
    	}
    	int rows=capacity/SEATS_PER_ROW;
    	List<Seat> seats=new ArrayList<>();
    	for(int row=1;row<=rows;row++) {
    		for(int col=0;col<SEATS_PER_ROW;col++) {
    			String seatNumber=row+""+(char)(col+'A');
    			Seat seat = new Seat();
    			seat.setFlight(flight);
    			seat.setSeatNumber(seatNumber);
    			seat.setStatus(SeatStatus.AVAILABLE);
    			seats.add(seat);
    		}
    	}
    	seatRepository.saveAll(seats);
    }
    
    public List<SeatResponseDto> getSeatsByFlight(Long flightId) {

        flightRepository.findById(flightId)
                .orElseThrow(() ->
                        new FlightNotFoundException("Flight does not exist"));

        return seatRepository.findByFlightFlightId(flightId)
                .stream()
                .map(this::convertToResponseDto)
                .toList();
    }
    
    private SeatResponseDto convertToResponseDto(Seat seat) {

        SeatResponseDto response = new SeatResponseDto();

        response.setSeatId(seat.getSeatId());
        response.setFlightId(seat.getFlight().getFlightId());
        response.setSeatNumber(seat.getSeatNumber());
        response.setStatus(seat.getStatus());

        return response;
    }
}
