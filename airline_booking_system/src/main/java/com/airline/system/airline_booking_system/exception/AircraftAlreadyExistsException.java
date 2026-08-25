package com.airline.system.airline_booking_system.exception;

public class AircraftAlreadyExistsException extends RuntimeException {
	public AircraftAlreadyExistsException(String message) {
		super(message);
	}
}
