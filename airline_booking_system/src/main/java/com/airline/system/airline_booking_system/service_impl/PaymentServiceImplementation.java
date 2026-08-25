package com.airline.system.airline_booking_system.service_impl;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.airline.system.airline_booking_system.Repository.BookingRepository;
import com.airline.system.airline_booking_system.Repository.BookingSeatRepository;
import com.airline.system.airline_booking_system.Repository.PassengerRepository;
import com.airline.system.airline_booking_system.Repository.SeatRepository;
import com.airline.system.airline_booking_system.dto.CreatePaymentOrderResponseDto;
import com.airline.system.airline_booking_system.dto.VerifyPaymentRequestDto;
import com.airline.system.airline_booking_system.entity.Booking;
import com.airline.system.airline_booking_system.entity.BookingSeat;
import com.airline.system.airline_booking_system.entity.Flight;
import com.airline.system.airline_booking_system.entity.Passenger;
import com.airline.system.airline_booking_system.entity.Seat;
import com.airline.system.airline_booking_system.enums.BookingStatus;
import com.airline.system.airline_booking_system.enums.FlightStatus;
import com.airline.system.airline_booking_system.enums.SeatStatus;
import com.airline.system.airline_booking_system.exception.PaymentOrderCreationException;
import com.airline.system.airline_booking_system.exception.SeatHoldServiceException;
import com.airline.system.airline_booking_system.service.BookingService;
import com.airline.system.airline_booking_system.service.PaymentService;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.Utils;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PaymentServiceImplementation implements PaymentService {

	private final RedisTemplate<String, String> redisTemplate;
    private final BookingRepository bookingRepository;
    private final BookingSeatRepository bookingSeatRepository;
    private final PassengerRepository passengerRepository;
    private final SeatHoldService seatHoldService;
    private final BookingService bookingService; 
    private final SeatRepository seatRepository;
    
    @Value("${razorpay.key.id}")
    private String razorpayKeyId;

    @Value("${razorpay.key.secret}")
    private String razorpayKeySecret;

    @Override
    @Transactional(noRollbackFor = PaymentOrderCreationException.class)
    public CreatePaymentOrderResponseDto createPaymentOrder(
            Long bookingId,
            Long userId) {

        // 1. Find booking
        Booking booking = bookingRepository.findById(bookingId).orElseThrow(() ->new IllegalArgumentException("Booking does not exist"));
        
        // 2. Verify booking belongs to this user
        if (!booking.getUser().getUserId().equals(userId)) {
        	throw new IllegalStateException("You are not allowed to make payment for this booking");
        }

        // 3. Booking must be PENDING
        if (booking.getBookingStatus() != BookingStatus.PENDING) {
            throw new IllegalStateException("Booking is not in PENDING state");
        }
        Flight flight = booking.getFlight();
        if (flight.getStatus() == FlightStatus.CANCELLED) {
            throw new IllegalStateException("Payment cannot be made because the flight is cancelled");
        }
        // 4. Get booking seats
        List<BookingSeat> bookingSeats =bookingSeatRepository.findByBookingBookingId(bookingId);

        if (bookingSeats.isEmpty()) {
            throw new IllegalStateException("Booking has no seats");
        }

        // 5. Passenger details must be entered
        List<Passenger> passengers =passengerRepository.findByBookingBookingId(bookingId);

        if (passengers.size() != bookingSeats.size()) {
            throw new IllegalStateException("Passenger details are incomplete");
        }
        
        // 6. Verify every seat is still held by this user
        for (BookingSeat bookingSeat : bookingSeats) {

            Seat seat = bookingSeat.getSeat();

            Long flightId =seat.getFlight().getFlightId();

            boolean heldByUser =seatHoldService.isSeatHeldByUser(flightId,seat.getSeatId(),userId);

            if (!heldByUser) {
                throw new SeatHoldServiceException("Seat " + seat.getSeatNumber()+ " hold has expired");
            }

            // Seat should still be RESERVED
            if (seat.getStatus() != SeatStatus.RESERVED) {
                throw new IllegalStateException("Seat " + seat.getSeatNumber()+ " is not reserved");
            }
        }

        // 7. Get booking amount
        BigDecimal totalAmount =booking.getTotalAmount();

        if (totalAmount == null ||totalAmount.compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalStateException("Invalid booking amount");
        }

        // 8. Convert INR to paise
        
     // 9. Reuse existing Razorpay order
        if (booking.getRazorpayOrderId() != null) {
            return new CreatePaymentOrderResponseDto(bookingId,booking.getRazorpayOrderId(),razorpayKeyId,booking.getTotalAmount(),"INR");
        }
        
     // 8. Extend seat holds for payment
        for (BookingSeat bookingSeat : bookingSeats) {
            Seat seat = bookingSeat.getSeat();
            extendHold(seat.getFlight().getFlightId(),seat.getSeatId(),userId);
        }
        

        long amountInPaise =totalAmount.multiply(BigDecimal.valueOf(100)).longValueExact();
        try {

            // 9. Create Razorpay client
            RazorpayClient razorpayClient =new RazorpayClient(razorpayKeyId,razorpayKeySecret);

            // 10. Create Razorpay order
            JSONObject options = new JSONObject();

            options.put("amount",amountInPaise);

            options.put("currency","INR");

            options.put("receipt","booking_" + bookingId);

            Order order =razorpayClient.orders.create(options);

            // 11. Get Razorpay order ID
            String razorpayOrderId =order.get("id");

            // 12. Save Razorpay order ID
            booking.setRazorpayOrderId(razorpayOrderId);

            bookingRepository.save(booking);

            // 13. Return payment information
            return new CreatePaymentOrderResponseDto(bookingId,razorpayOrderId,razorpayKeyId,totalAmount,"INR");

        } catch (Exception e) {
//        	
//        	for (BookingSeat bookingSeat : bookingSeats) {
//
//                Seat seat = bookingSeat.getSeat();
//
//                seatHoldService.releaseSeat(seat.getFlight().getFlightId(),seat.getSeatId());
//
//                // Also restore database status
//                seat.setStatus(SeatStatus.AVAILABLE);
//            }
//
//            seatRepository.saveAll(
//                    bookingSeats.stream()
//                            .map(BookingSeat::getSeat)
//                            .toList()
//            );
//            booking.setBookingStatus(BookingStatus.CANCELLED);
            throw new RuntimeException("Unable to create Razorpay payment order",e);
        }
    }
    
    @Transactional
    public void extendHold(Long flightId, Long seatId, Long userId) {

        // 1. Generate Redis key
        String key =seatHoldService.generateKey(flightId, seatId);

        // 2. Check whether the hold still exists
        String heldUserId = redisTemplate.opsForValue().get(key);

        if (heldUserId == null) {
            throw new SeatHoldServiceException(
                    "Seat hold has expired for seat " + seatId);
        }

        // 3. Verify that the same user owns the hold
        if (!heldUserId.equals(userId.toString())) {
            throw new SeatHoldServiceException(
                    "You do not own the seat hold for seat " + seatId);
        }
        

        // 4. Extend TTL to 5 minutes
        Boolean extended = redisTemplate.expire(
                key,
                Duration.ofMinutes(5)
        );

        if (!Boolean.TRUE.equals(extended)) {
            throw new SeatHoldServiceException(
                    "Unable to extend seat hold for seat " + seatId);
        }
    }

    @Override
    @Transactional
    public void verifyPayment(
            Long bookingId,
            Long userId,
            VerifyPaymentRequestDto request) {

        // 1. Find booking
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Booking does not exist"));

        // 2. Verify booking belongs to this user
        if (!booking.getUser().getUserId().equals(userId)) {
            throw new IllegalStateException(
                    "You are not allowed to verify this booking");
        }

        // 3. Booking must still be PENDING
        if (booking.getBookingStatus() != BookingStatus.PENDING) {
            throw new IllegalStateException(
                    "Booking is not in PENDING state");
        }

        // 4. Razorpay order must exist
        if (booking.getRazorpayOrderId() == null) {
            throw new IllegalStateException(
                    "No Razorpay order exists for this booking");
        }

        // 5. Build verification attributes
        JSONObject attributes = new JSONObject();

        attributes.put(
                "razorpay_order_id",
                booking.getRazorpayOrderId()
        );

        attributes.put(
                "razorpay_payment_id",
                request.getRazorpayPaymentId()
        );

        attributes.put(
                "razorpay_signature",
                request.getRazorpaySignature()
        );

        try {

            // 6. Verify Razorpay signature
            boolean verified = Utils.verifyPaymentSignature(
                    attributes,
                    razorpayKeySecret
            );

            if (!verified) {
                throw new IllegalStateException(
                        "Razorpay payment signature verification failed"
                );
            }

        } catch (IllegalStateException e) {

            // Preserve our own business exception
            throw e;

        } catch (Exception e) {

            throw new IllegalStateException(
                    "Unable to verify Razorpay payment",
                    e
            );
        }

        // 7. Save payment information
        booking.setRazorpayPaymentId(
                request.getRazorpayPaymentId()
        );

        booking.setRazorpaySignature(
                request.getRazorpaySignature()
        );

        bookingRepository.save(booking);

        // 8. Confirm booking
        bookingService.confirmBooking(
                bookingId,
                userId
        );
    }
}