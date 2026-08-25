package com.airline.system.airline_booking_system.service;

import java.util.List;

import com.airline.system.airline_booking_system.dto.CreateUserRequestDto;
import com.airline.system.airline_booking_system.dto.UpdateUserRequestDto;
import com.airline.system.airline_booking_system.dto.UserResponseDto;

public interface UserService {
	
	
	
	UserResponseDto updateUser(Long id,UpdateUserRequestDto request);

	UserResponseDto deactivateUser(Long id);
	
	UserResponseDto getUserById(Long id);
	
	List<UserResponseDto> getAllUsers();

	UserResponseDto createUser(CreateUserRequestDto request);
	public UserResponseDto getMyProfile(String email);
}
