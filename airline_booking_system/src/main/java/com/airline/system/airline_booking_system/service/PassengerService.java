package com.airline.system.airline_booking_system.service;

import java.util.List;

import com.airline.system.airline_booking_system.dto.PassengerRequestDto;

public interface PassengerService {
	void addPassengers(
	        Long bookingId,
	        List<PassengerRequestDto> passengers,
	        Long userId);
}
