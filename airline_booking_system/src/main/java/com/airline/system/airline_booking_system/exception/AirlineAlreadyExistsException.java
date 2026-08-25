package com.airline.system.airline_booking_system.exception;

public class AirlineAlreadyExistsException extends RuntimeException{
	
	public AirlineAlreadyExistsException(String message) {
		super(message);
	}
}
