package com.airline.system.airline_booking_system.Repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.airline.system.airline_booking_system.entity.Airport;

public interface AirportRepository extends JpaRepository<Airport,Long>{
	
	Optional<Airport> findByIataCode(String iataCode);
	
	boolean existsByIataCode(String iataCode);
}
