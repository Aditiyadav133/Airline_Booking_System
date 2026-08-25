package com.airline.system.airline_booking_system.exception;

public class FlightAlreadyCancelledException  extends RuntimeException{
	
	public FlightAlreadyCancelledException(String msg) {
		super(msg);
	}
}
