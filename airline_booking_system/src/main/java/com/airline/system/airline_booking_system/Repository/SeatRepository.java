package com.airline.system.airline_booking_system.Repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.airline.system.airline_booking_system.entity.Seat;
import com.airline.system.airline_booking_system.enums.SeatStatus;

@Repository
public interface SeatRepository extends JpaRepository<Seat,Long>{
	
	Optional<Seat> findByFlightFlightIdAndSeatNumber(Long flightId,String seatNumber);

	List<Seat> findByFlightFlightId(Long flightId);

	boolean existsByFlightFlightIdAndSeatNumber(Long flightId,String seatNumber);
	
	long countByFlightFlightIdAndStatus(Long flightId,SeatStatus status);
	
	Optional<Seat> findBySeatIdAndFlight_FlightId(
            Long seatId,
            Long flightId
    );
}
