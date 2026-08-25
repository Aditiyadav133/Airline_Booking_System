package com.airline.system.airline_booking_system.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.airline.system.airline_booking_system.enums.FlightStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Flight {
	
	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private Long flightId;
	
	@Column(nullable=false)
	private String flightNumber;
	
	@ManyToOne
	@JoinColumn(name="airline_id",nullable=false)
	private Airline airline;
	
	@ManyToOne
	@JoinColumn(name="aircraft_id",nullable=false)
	private Aircraft aircraft;
	
	@ManyToOne
	@JoinColumn(name="source_airport_id",nullable=false)
	private Airport sourceAirport;

	@ManyToOne
	@JoinColumn(name="destination_airport_id",nullable=false)
	private Airport destinationAirport;
	
	@Column(nullable=false)
	private LocalDateTime departureTime;

	@Column(nullable=false)
	private LocalDateTime arrivalTime;
	
	@Column(nullable = false, precision = 10, scale = 2)
	private BigDecimal basePrice;
	
	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private FlightStatus status;
	
	@Column(nullable = false)
	private Integer capacity;
	
	 @OneToMany(mappedBy = "flight")
	 private List<Seat> seats;
}
