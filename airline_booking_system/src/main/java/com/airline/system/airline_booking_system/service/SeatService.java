package com.airline.system.airline_booking_system.service;

import java.util.List;

import org.jspecify.annotations.Nullable;

import com.airline.system.airline_booking_system.dto.SeatResponseDto;
import com.airline.system.airline_booking_system.entity.Flight;

public interface SeatService {

    void generateSeatsForFlight(Flight flight);
    
    List<SeatResponseDto> getSeatsByFlight(Long flightId);
    
}