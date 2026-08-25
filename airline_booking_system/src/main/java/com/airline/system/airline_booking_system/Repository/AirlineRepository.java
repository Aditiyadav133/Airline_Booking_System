package com.airline.system.airline_booking_system.Repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.airline.system.airline_booking_system.entity.Airline;

@Repository
public interface AirlineRepository extends JpaRepository<Airline,Long>{
	
	Optional<Airline> findByAirlineCode(String airlineCode);
	boolean existsByAirlineCode(String airlineCode);
	boolean existsByAirlineName(String airlineName);
	boolean existsByEmail(String email);
}
