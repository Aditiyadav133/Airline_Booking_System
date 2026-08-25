package com.airline.system.airline_booking_system.exception;

public class RefreshTokenExpiredException extends RuntimeException {
	
	public RefreshTokenExpiredException(String msg) {
		super(msg);
	}
	
}
