package com.airline.system.airline_booking_system.service_impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.airline.system.airline_booking_system.Repository.BookingRepository;
import com.airline.system.airline_booking_system.Repository.BookingSeatRepository;
import com.airline.system.airline_booking_system.Repository.PassengerRepository;
import com.airline.system.airline_booking_system.Repository.SeatRepository;
import com.airline.system.airline_booking_system.entity.Booking;
import com.airline.system.airline_booking_system.entity.BookingSeat;
import com.airline.system.airline_booking_system.entity.Passenger;
import com.airline.system.airline_booking_system.entity.Seat;
import com.airline.system.airline_booking_system.enums.BookingStatus;
import com.airline.system.airline_booking_system.enums.SeatStatus;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BookingCleanupService {
	
	private final SeatRepository seatRepository;
	private final SeatHoldService seatHoldService;
    private final BookingRepository bookingRepository;
    private final BookingSeatRepository bookingSeatRepository;
    
    @Scheduled(fixedRate = 30000)
    @Transactional
    public void cleanupExpiredBookings() {

        List<Booking> pendingBookings =bookingRepository.findByBookingStatus(BookingStatus.PENDING);

        for (Booking booking : pendingBookings) {

            // 1. Get seats associated with this booking
            List<BookingSeat> bookingSeats =bookingSeatRepository.findByBookingBookingId(booking.getBookingId());

            if (bookingSeats.isEmpty()) {
                continue;
            }

            boolean expired = false;

            // 2. Check whether the Redis hold still exists
            for (BookingSeat bookingSeat : bookingSeats) {

                Seat seat = bookingSeat.getSeat();

                Long flightId = seat.getFlight().getFlightId();
                Long seatId = seat.getSeatId();
                Long userId = booking.getUser().getUserId();

                if (!seatHoldService.isSeatHeldByUser(
                        flightId,
                        seatId,
                        userId)) {

                    expired = true;
                    break;
                }
            }

            // 3. If at least one Redis hold expired
            if (expired) {

                List<Seat> seatsToRelease = new ArrayList<>();

                for (BookingSeat bookingSeat : bookingSeats) {

                    Seat seat = bookingSeat.getSeat();

                    // Change RESERVED → AVAILABLE
                    if (seat.getStatus() == SeatStatus.RESERVED) {
                        seat.setStatus(SeatStatus.AVAILABLE);
                        seatsToRelease.add(seat);
                    }

                    // Remove Redis key
                    seatHoldService.releaseSeat(
                            seat.getFlight().getFlightId(),
                            seat.getSeatId()
                    );
                }

                // 4. Save released seats
                seatRepository.saveAll(seatsToRelease);

                // 5. Cancel booking
                booking.setBookingStatus(BookingStatus.CANCELLED);
                bookingRepository.save(booking);
                
            }
        }
    }
    
    private String generateKey(Long flightId, Long seatId) {
        return "seat:hold:flight:" + flightId + ":seat:" + seatId;
    }
}