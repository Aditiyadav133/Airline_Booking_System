package com.airline.system.airline_booking_system.exception;

public class AirportAlreadyExistsException extends RuntimeException {
	
	public AirportAlreadyExistsException(String message) {
		super(message);
	}
}
