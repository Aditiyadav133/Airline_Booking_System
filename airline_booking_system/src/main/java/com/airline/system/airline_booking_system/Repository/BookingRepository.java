package com.airline.system.airline_booking_system.Repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.airline.system.airline_booking_system.entity.Booking;
import com.airline.system.airline_booking_system.enums.BookingStatus;

import org.springframework.data.repository.query.Param;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
	
    List<Booking> findByBookingStatus(BookingStatus bookingStatus);
    boolean existsByFlightFlightId(Long flightId);
    Page<Booking> findByUserUserId(Long userId,Pageable pageable);
    List<Booking> findByFlight_FlightId(Long flightId);
    
    @Query("""
    	    SELECT b
    	    FROM Booking b
    	    WHERE (:status IS NULL OR b.bookingStatus = :status)
    	      AND (:flightId IS NULL OR b.flight.flightId = :flightId)
    	      AND (:userId IS NULL OR b.user.userId = :userId)
    	""")
    	Page<Booking> findBookingsForAdmin(
    	        @Param("status") BookingStatus status,
    	        @Param("flightId") Long flightId,
    	        @Param("userId") Long userId,
    	        Pageable pageable
    	);
}
