package com.airline.system.airline_booking_system.exception;

public class FlightNotFoundException extends RuntimeException{
	
	public FlightNotFoundException(String message) {
		super(message);
	}
	
}
