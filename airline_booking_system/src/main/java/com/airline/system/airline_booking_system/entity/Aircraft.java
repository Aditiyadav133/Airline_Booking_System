package com.airline.system.airline_booking_system.entity;

import com.airline.system.airline_booking_system.enums.AircraftStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Aircraft {
	
	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private Long aircraftId;
	
	@Column(unique=true,nullable=false)
	private String registrationNumber;
	
	@Column(nullable=false)
	private String model;
	
	@Column(nullable=false)
	private Integer capacity;
	
	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private AircraftStatus status;
	
	@ManyToOne
	@JoinColumn(name = "airline_id", nullable = false)
	private Airline airline;
}
