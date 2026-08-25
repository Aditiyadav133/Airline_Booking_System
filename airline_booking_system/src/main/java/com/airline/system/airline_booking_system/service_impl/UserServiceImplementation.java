package com.airline.system.airline_booking_system.service_impl;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.airline.system.airline_booking_system.Repository.UserRepository;
import com.airline.system.airline_booking_system.dto.CreateUserRequestDto;
import com.airline.system.airline_booking_system.dto.UpdateUserRequestDto;
import com.airline.system.airline_booking_system.dto.UserResponseDto;
import com.airline.system.airline_booking_system.entity.User;
import com.airline.system.airline_booking_system.enums.Role;
import com.airline.system.airline_booking_system.exception.UserAlreadyExistsException;
import com.airline.system.airline_booking_system.exception.UserNotFoundException;
import com.airline.system.airline_booking_system.service.UserService;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserServiceImplementation implements UserService{
	
	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	
	@Override
	@Transactional
	public UserResponseDto createUser(CreateUserRequestDto request) {
		if(userRepository.existsByEmail(request.getEmail())) throw new UserAlreadyExistsException("email already exists");
		if(userRepository.existsByPhoneNumber(request.getPhoneNumber())) throw new UserAlreadyExistsException("phone number already exists");
		User user=new User();
		user.setFirstName(request.getFirstName());
		user.setLastName(request.getLastName());
		user.setEmail(request.getEmail());
		user.setPassword(passwordEncoder.encode(request.getPassword()));
		user.setPhoneNumber(request.getPhoneNumber());
		user.setRole(Role.CUSTOMER);
		user.setEnabled(true);
		user.setAccountNonLocked(true);
		User newUser=userRepository.save(user);
		return createResponse(newUser);
	}

	private UserResponseDto createResponse(User user) {
		UserResponseDto response=new UserResponseDto();
		response.setUserId(user.getUserId());
		response.setFirstName(user.getFirstName());
		response.setLastName(user.getLastName());
		response.setEmail(user.getEmail());
		response.setPhoneNumber(user.getPhoneNumber());
		response.setRole(user.getRole());
		response.setEnabled(user.isEnabled());
		response.setAccountNonLocked(user.isAccountNonLocked());
		return response;
	}

	@Override
	@Transactional
	public UserResponseDto updateUser(Long id, UpdateUserRequestDto request) {
		if(userRepository.existsByPhoneNumberExcludingUser(request.getPhoneNumber(),id)) throw new UserAlreadyExistsException("phone number already exists");
		User user=userRepository.findById(id).orElseThrow(() -> new UserNotFoundException("user not exists"));
		user.setFirstName(request.getFirstName());
		user.setLastName(request.getLastName());
		user.setPhoneNumber(request.getPhoneNumber());
		User updatedUser=userRepository.save(user);
		return createResponse(updatedUser);
	}

	@Override
	@Transactional
	public UserResponseDto deactivateUser(Long id) {
		User user=userRepository.findById(id).orElseThrow(() ->  new UserNotFoundException("user does not exists"));
		user.setAccountNonLocked(false);
		user.setEnabled(false);
		User updatedUser = userRepository.save(user);
		return createResponse(updatedUser);
	}

	@Override
	public UserResponseDto getUserById(Long id) {
		User user=userRepository.findById(id).orElseThrow(() -> new UserNotFoundException("user does not exists"));
		return createResponse(user);
	}

	@Override
	public List<UserResponseDto> getAllUsers() {
		return userRepository.findAll()
	            .stream()
	            .map(this::createResponse)
	            .toList();
	}
	
	@Override
	public UserResponseDto getMyProfile(String email) {

	    User user = userRepository.findByEmail(email)
	            .orElseThrow(() ->
	                    new UserNotFoundException(
	                            "User not found"
	                    )
	            );

	    return createResponse(user);
	}
}
