package com.airline.system.airline_booking_system.service;

import com.airline.system.airline_booking_system.dto.LoginRequestDto;
import com.airline.system.airline_booking_system.dto.LoginResponseDto;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public interface AuthenticationService {

	LoginResponseDto login(
	        LoginRequestDto request,
	        HttpServletResponse response);
	
	LoginResponseDto refreshAccessToken(HttpServletRequest request);
	
	void logout(HttpServletRequest request,HttpServletResponse response);
	
	
}