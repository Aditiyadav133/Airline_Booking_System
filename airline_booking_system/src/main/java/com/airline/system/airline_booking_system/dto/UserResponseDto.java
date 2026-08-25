package com.airline.system.airline_booking_system.dto;

import com.airline.system.airline_booking_system.enums.Role;

import lombok.Data;

@Data
public class UserResponseDto {
	
	private Long userId;
	private String firstName;
	private String lastName;
	private String email;
	private String phoneNumber;
	private Role role;
	private boolean enabled;
	private boolean accountNonLocked;
}
