package com.airline.system.airline_booking_system.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.airline.system.airline_booking_system.entity.Passenger;

@Repository
public interface PassengerRepository extends JpaRepository<Passenger, Long>{
	
	List<Passenger> findByBookingBookingId(Long bookingId);
	
	boolean existsByBookingSeatBookingSeatId(Long bookingSeatId);
}
