package com.airline.system.airline_booking_system.Repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.airline.system.airline_booking_system.entity.Aircraft;

@Repository
public interface AircraftRepository extends JpaRepository<Aircraft,Long>{
	
	Optional<Aircraft> findByRegistrationNumber(String registrationNumber);
	boolean existsByAirlineAirlineId(Long airlineId);
	boolean existsByRegistrationNumber(String registrationNumber);
}
