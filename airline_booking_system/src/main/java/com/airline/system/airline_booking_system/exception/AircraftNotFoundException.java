package com.airline.system.airline_booking_system.exception;

public class AircraftNotFoundException extends RuntimeException{
	public AircraftNotFoundException(String message) {
		super(message);
	}
}
