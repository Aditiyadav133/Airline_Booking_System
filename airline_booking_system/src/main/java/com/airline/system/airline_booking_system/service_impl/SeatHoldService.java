package com.airline.system.airline_booking_system.service_impl;

import java.time.Duration;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import com.airline.system.airline_booking_system.Repository.FlightRepository;
import com.airline.system.airline_booking_system.Repository.SeatRepository;
import com.airline.system.airline_booking_system.entity.Flight;
import com.airline.system.airline_booking_system.entity.Seat;
import com.airline.system.airline_booking_system.enums.FlightStatus;
import com.airline.system.airline_booking_system.enums.SeatStatus;
import com.airline.system.airline_booking_system.exception.FlightNotFoundException;
import com.airline.system.airline_booking_system.exception.SeatHoldServiceException;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SeatHoldService {

    private final RedisTemplate<String, String> redisTemplate;
    private final SeatRepository seatRepository;
    private final FlightRepository flightRepository;
    
    private static final Duration HOLD_DURATION = Duration.ofMinutes(10);

    public String generateKey(Long flightId, Long seatId) {
        return "seat:hold:flight:" + flightId + ":seat:" + seatId;
    }

    public void holdSeats(Long flightId, List<Long> seatIds, Long userId) {
    	
    	Flight flight = flightRepository.findById(flightId)
    	        .orElseThrow(() ->new FlightNotFoundException("Flight does not exist"));

    	if (flight.getStatus() == FlightStatus.CANCELLED) {
    	    throw new IllegalStateException("Seats cannot be held because the flight is cancelled");
    	}
    	
        // 1. Prevent duplicate seat IDs
        Set<Long> uniqueSeatIds = new HashSet<>(seatIds);

        if (uniqueSeatIds.size() != seatIds.size()) {
            throw new SeatHoldServiceException("Duplicate seat IDs are not allowed");
        }

        // Store the actual Seat entities
        List<Seat> seats = new ArrayList<>();

        // 2. Validate ALL seats first
        for (Long seatId : seatIds) {

            Seat seat = seatRepository.findBySeatIdAndFlight_FlightId(seatId, flightId).orElseThrow(() ->new SeatHoldServiceException("Seat " + seatId +" does not belong to this flight"));

            // 3. Seat must not already be BOOKED
            if (seat.getStatus() == SeatStatus.BOOKED) {
                throw new SeatHoldServiceException("Seat " + seatId + " is already booked");
            }

            // 4. Seat must not already be RESERVED
            if (seat.getStatus() == SeatStatus.RESERVED) {
                throw new SeatHoldServiceException("Seat " + seatId + " is already reserved");
            }

            // 5. Redis must not already contain the hold
            String key = generateKey(flightId, seatId);

            if (Boolean.TRUE.equals(redisTemplate.hasKey(key))) {
                throw new SeatHoldServiceException("Seat " + seatId +" is currently held by another user");
            }

            seats.add(seat);
        }

        /*
         * 6. Try to acquire Redis hold for every seat.
         */
        List<Long> acquiredSeatIds = new ArrayList<>();

        for (Long seatId : seatIds) {

            String key = generateKey(flightId, seatId);

            Boolean acquired = redisTemplate.opsForValue().setIfAbsent(
                            key,
                            userId.toString(),
                            HOLD_DURATION
                    );

            if (!Boolean.TRUE.equals(acquired)) {

                // Roll back Redis holds already acquired
                for (Long acquiredSeatId : acquiredSeatIds) {

                    String acquiredKey =generateKey(flightId, acquiredSeatId);

                    redisTemplate.delete(acquiredKey);
                }

                throw new SeatHoldServiceException("One or more selected seats are no longer available");
            }

            acquiredSeatIds.add(seatId);
        }

        /*
         * 7. All Redis holds succeeded.
         * Now update database seats to RESERVED.
         */
        for (Seat seat : seats) {
            seat.setStatus(SeatStatus.RESERVED);
        }

        seatRepository.saveAll(seats);
    }
    public void releaseSeat(Long flightId, Long seatId) {

        String key = generateKey(flightId, seatId);

        redisTemplate.delete(key);
    }

    public void releaseSeats(Long flightId, List<Long> seatIds) {

        for (Long seatId : seatIds) {
            releaseSeat(flightId, seatId);
        }
    }

    public boolean isSeatHeld(Long flightId, Long seatId) {

        String key = generateKey(flightId, seatId);

        return Boolean.TRUE.equals(
                redisTemplate.hasKey(key)
        );
    }
    
    public boolean isSeatHeldByUser(
            Long flightId,
            Long seatId,
            Long userId) {

        String key = generateKey(flightId, seatId);

        String holder =
                redisTemplate.opsForValue().get(key);

        return holder != null
                && holder.equals(userId.toString());
    }
    
}