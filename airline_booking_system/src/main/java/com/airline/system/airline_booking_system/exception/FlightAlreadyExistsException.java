package com.airline.system.airline_booking_system.exception;

public class FlightAlreadyExistsException extends RuntimeException{
	
	public FlightAlreadyExistsException(String message) {
		super(message);
	}

}
