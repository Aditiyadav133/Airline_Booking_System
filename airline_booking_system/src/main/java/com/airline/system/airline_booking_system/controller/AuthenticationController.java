package com.airline.system.airline_booking_system.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.airline.system.airline_booking_system.dto.CreateUserRequestDto;
import com.airline.system.airline_booking_system.dto.LoginRequestDto;
import com.airline.system.airline_booking_system.dto.LoginResponseDto;
import com.airline.system.airline_booking_system.dto.UserResponseDto;
import com.airline.system.airline_booking_system.service.AuthenticationService;
import com.airline.system.airline_booking_system.service.UserService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
public class AuthenticationController {
	
	private final AuthenticationService authenticationService;
	private final UserService userService;
	
	@PostMapping("/login")
	public ResponseEntity<LoginResponseDto> login(@RequestBody LoginRequestDto request,HttpServletResponse response){
		return ResponseEntity.ok(authenticationService.login(request, response));
	}
	
	@PostMapping("/refresh")
	public ResponseEntity<LoginResponseDto> refreshAccessToken(HttpServletRequest request) {

	    return ResponseEntity.ok(
	            authenticationService.refreshAccessToken(request));
	}
	
	@PostMapping("/logout")
	public ResponseEntity<String> logout(
	        HttpServletRequest request,
	        HttpServletResponse response) {

	    authenticationService.logout(request, response);

	    return ResponseEntity.ok("Logged out successfully.");
	}
	
	@PostMapping("/register")
    public ResponseEntity<UserResponseDto> registerUser(
            @Valid @RequestBody CreateUserRequestDto request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(userService.createUser(request));
    }
}
