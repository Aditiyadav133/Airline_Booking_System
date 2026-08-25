package com.airline.system.airline_booking_system.exception;

import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;

import lombok.Data;

@Data
public class ApiError {
	private LocalDateTime timestamp;
	private String message;
	private HttpStatus errorCode;
	
	ApiError(){
		this.timestamp=LocalDateTime.now();
	}
	
	ApiError(String message,HttpStatus errorCode){
		this.timestamp=LocalDateTime.now();
		this.message=message;
		this.errorCode=errorCode;
	}
}
