package com.airline.system.airline_booking_system.Repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.airline.system.airline_booking_system.entity.BookingSeat;

@Repository
public interface BookingSeatRepository
        extends JpaRepository<BookingSeat, Long> {

    List<BookingSeat> findByBookingBookingId(Long bookingId);
    Optional<BookingSeat> findByBookingBookingIdAndSeatSeatId(
            Long bookingId,
            Long seatId);
    
    Optional<BookingSeat> findByBookingBookingIdAndBookingSeatId(
            Long bookingId,
            Long bookingSeatId);
}