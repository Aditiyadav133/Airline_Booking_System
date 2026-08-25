package com.airline.system.airline_booking_system.exception;

public class SameAirportException extends RuntimeException{
	
	public SameAirportException(String msg) {
		super(msg);
	}
}
