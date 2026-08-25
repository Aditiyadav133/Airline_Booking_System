package com.airline.system.airline_booking_system.exception;

public class AirportNotFoundException extends RuntimeException{
	public AirportNotFoundException(String message) {
		super(message);
	}
}
