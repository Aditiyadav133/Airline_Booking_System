package com.airline.system.airline_booking_system.exception;

public class BookingNotFoundException extends  RuntimeException{
	
	public BookingNotFoundException(String msg) {
		super(msg);
	}

}
