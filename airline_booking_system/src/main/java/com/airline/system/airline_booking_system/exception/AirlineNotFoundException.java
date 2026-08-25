package com.airline.system.airline_booking_system.exception;

public class AirlineNotFoundException extends RuntimeException{
	
	public AirlineNotFoundException(String message) {
		super(message);
	}
}
