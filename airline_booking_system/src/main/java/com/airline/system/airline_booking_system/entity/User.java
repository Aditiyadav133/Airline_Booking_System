package com.airline.system.airline_booking_system.entity;

import com.airline.system.airline_booking_system.enums.Role;
import com.airline.system.airline_booking_system.service.UserService;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class User {
	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private Long userId;
	
	@Column(nullable=false)
	private String firstName;
	
	private String lastName;
	
	@Column(nullable=false,unique=true)
	private String email;
	
	@Column(nullable=false)
	private String password;
	
	@Column(nullable=false,unique=true,length=10)
	private String phoneNumber;
	
	@Enumerated(EnumType.STRING)
	@Column(nullable=false)
	private Role role;
	
	@Column(nullable=false)
	private boolean enabled;
	
	@Column(nullable = false)
	private boolean accountNonLocked;
	
//	@OneToMany(mappedBy = "user")
//	private List<Booking> bookings = new ArrayList<>();
}
