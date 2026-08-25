package com.airline.system.airline_booking_system.service_impl;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.airline.system.airline_booking_system.Repository.BookingRepository;
import com.airline.system.airline_booking_system.Repository.BookingSeatRepository;
import com.airline.system.airline_booking_system.Repository.FlightRepository;
import com.airline.system.airline_booking_system.Repository.PassengerRepository;
import com.airline.system.airline_booking_system.Repository.SeatRepository;
import com.airline.system.airline_booking_system.Repository.UserRepository;
import com.airline.system.airline_booking_system.dto.AdminBookingResponseDto;
import com.airline.system.airline_booking_system.dto.BookingDetailsResponseDto;
import com.airline.system.airline_booking_system.dto.BookingHistoryResponseDto;
import com.airline.system.airline_booking_system.dto.BookingResponseDto;
import com.airline.system.airline_booking_system.dto.BookingSeatResponseDto;
import com.airline.system.airline_booking_system.dto.CreateBookingRequestDto;
import com.airline.system.airline_booking_system.dto.PassengerRequestDto;
import com.airline.system.airline_booking_system.dto.PassengerResponseDto;
import com.airline.system.airline_booking_system.entity.Booking;
import com.airline.system.airline_booking_system.entity.BookingSeat;
import com.airline.system.airline_booking_system.entity.Flight;
import com.airline.system.airline_booking_system.entity.Passenger;
import com.airline.system.airline_booking_system.entity.Seat;
import com.airline.system.airline_booking_system.entity.User;
import com.airline.system.airline_booking_system.enums.BookingStatus;
import com.airline.system.airline_booking_system.enums.FlightStatus;
import com.airline.system.airline_booking_system.enums.SeatStatus;
import com.airline.system.airline_booking_system.exception.BookingNotFoundException;
import com.airline.system.airline_booking_system.exception.FlightNotFoundException;
import com.airline.system.airline_booking_system.exception.SeatHoldServiceException;
import com.airline.system.airline_booking_system.exception.UserNotFoundException;
import com.airline.system.airline_booking_system.service.BookingService;

import lombok.RequiredArgsConstructor;

import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
@Service
@RequiredArgsConstructor
public class BookingServiceImplementation implements BookingService {

    private final BookingRepository bookingRepository;
    private final PassengerRepository passengerRepository;
    private final FlightRepository flightRepository;
    private final SeatRepository seatRepository;
    private final UserRepository userRepository;
    private final SeatHoldService seatHoldService;
    private final BookingSeatRepository bookingSeatRepository;
    
    @Override
    @Transactional
    public BookingResponseDto createBooking(CreateBookingRequestDto request,Long userId) {
        Flight flight = flightRepository.findById(request.getFlightId()).orElseThrow(() ->new FlightNotFoundException("Flight does not exist"));
        if (flight.getStatus() == FlightStatus.CANCELLED) {
            throw new IllegalStateException("Booking cannot be created because the flight is cancelled");
        }
        List<Long> seatIds = request.getSeatIds();
        if (seatIds.isEmpty()) {
            throw new IllegalArgumentException("At least one seat must be selected");
        }
        Set<Long> uniqueSeatIds = new HashSet<>();
        for (Long seatId : seatIds) {
            if (!uniqueSeatIds.add(seatId)) {
                throw new IllegalArgumentException("Same seat cannot be selected multiple times");
            }
        }
        List<Seat> seats = new ArrayList<>();
        for (Long seatId : uniqueSeatIds) {
            Seat seat = seatRepository.findBySeatIdAndFlight_FlightId(seatId,request.getFlightId()).orElseThrow(() ->new IllegalArgumentException("Seat does not belong to this flight"));
            if (seat.getStatus() != SeatStatus.AVAILABLE) {
                throw new SeatHoldServiceException("Seat " + seat.getSeatNumber()+ " is currently unavailable");
            }
            seats.add(seat);
        }
        seatHoldService.holdSeats(request.getFlightId(),new ArrayList<>(uniqueSeatIds),userId);
        User user = userRepository.findById(userId).orElseThrow(() ->new UserNotFoundException("User does not exist"));
        BigDecimal totalAmount =flight.getBasePrice().multiply(BigDecimal.valueOf(uniqueSeatIds.size()));
        Booking booking = new Booking();
        booking.setUser(user);
        booking.setBookingDate(LocalDate.now());
        booking.setBookingStatus(BookingStatus.PENDING);
        booking.setTotalAmount(totalAmount);
        booking.setFlight(flight);
        Booking savedBooking =bookingRepository.save(booking);
        List<BookingSeat> bookingSeats =new ArrayList<>();
        for (Seat seat : seats) {
            BookingSeat bookingSeat =new BookingSeat();
            bookingSeat.setBooking(savedBooking);
            bookingSeat.setSeat(seat);
            bookingSeats.add(bookingSeat);
        }
        List<BookingSeat> savedBookingSeats =bookingSeatRepository.saveAll(bookingSeats);
        BookingResponseDto response =new BookingResponseDto();
        response.setBookingId(savedBooking.getBookingId());
        response.setUserId(user.getUserId());
        response.setFlightId(flight.getFlightId());
        response.setBookingDate(savedBooking.getBookingDate());
        response.setBookingStatus(savedBooking.getBookingStatus());
        response.setTotalAmount(savedBooking.getTotalAmount());
        List<BookingSeatResponseDto> bookingSeatResponses =savedBookingSeats.stream().map(bookingSeat -> {
                            BookingSeatResponseDto seatDto =new BookingSeatResponseDto();
                            seatDto.setBookingSeatId(bookingSeat.getBookingSeatId());
                            seatDto.setSeatId(bookingSeat.getSeat().getSeatId());
                            seatDto.setSeatNumber(bookingSeat.getSeat().getSeatNumber());
                            return seatDto;
                        }).toList();
        response.setBookingSeats(bookingSeatResponses);
        return response;
    }
    
    @Override
    @Transactional
    public BookingResponseDto confirmBooking(Long bookingId, Long userId) {

        // 1. Find booking
        Booking booking = bookingRepository.findById(bookingId).orElseThrow(() ->new IllegalArgumentException("Booking does not exist"));
        
        // 2. Make sure booking belongs to this user
        if (!booking.getUser().getUserId().equals(userId)) {
            throw new IllegalStateException("You are not allowed to confirm this booking");
        }

        // 3. Booking must still be PENDING
        if (booking.getBookingStatus() != BookingStatus.PENDING) {
            throw new IllegalStateException("Booking is not in PENDING state");
        }
        
        Flight flight = booking.getFlight();

        if (flight.getStatus() == FlightStatus.CANCELLED) {
            throw new IllegalStateException(
                    "Booking cannot be confirmed because the flight is cancelled");
        }
        
        // 4. Get all passengers
        List<Passenger> passengers =passengerRepository.findByBookingBookingId(bookingId);

        if (passengers.isEmpty()) {
            throw new IllegalStateException("Booking has no passengers");
        }
        List<BookingSeat> bookingSeats =
        	    bookingSeatRepository.findByBookingBookingId(bookingId);

        	if (bookingSeats.size() != passengers.size()) {
        	    throw new IllegalStateException(
        	        "Booking seat and passenger count do not match"
        	    );
        	}
        // 5. Verify every seat is still held by this user
        for (Passenger passenger : passengers) {
            BookingSeat bookingSeat =passenger.getBookingSeat();
            Seat seat =bookingSeat.getSeat();
            boolean heldByUser =seatHoldService.isSeatHeldByUser(seat.getFlight().getFlightId(),seat.getSeatId(),userId);

            if (!heldByUser) {
                throw new SeatHoldServiceException("Seat " + seat.getSeatNumber()+ " hold has expired");
            }

            // 6. Seat must not already be BOOKED
            if (seat.getStatus() == SeatStatus.BOOKED) {
                throw new IllegalStateException("Seat " + seat.getSeatNumber()+ " is already booked");
            }

            // Seat should currently be RESERVED
            if (seat.getStatus() != SeatStatus.RESERVED) {
                throw new IllegalStateException("Seat " + seat.getSeatNumber()+ " is not reserved");
            }
        }

        // 7. Mark seats as BOOKED
        for (Passenger passenger : passengers) {
            Seat seat =passenger.getBookingSeat().getSeat();
            seat.setStatus(SeatStatus.BOOKED);
        }

        // Save all updated seats
        List<Seat> seats = passengers.stream().map(passenger ->passenger.getBookingSeat().getSeat()).toList();
        seatRepository.saveAll(seats);

        // 8. Mark booking as CONFIRMED
        booking.setBookingStatus(BookingStatus.CONFIRMED);
        Booking confirmedBooking =bookingRepository.save(booking);

        // 9. Remove Redis holds
        for (Passenger passenger : passengers) {
            Seat seat =passenger.getBookingSeat().getSeat();
            seatHoldService.releaseSeat(seat.getFlight().getFlightId(),seat.getSeatId());
        }

        // 10. Build response
        BookingResponseDto response =new BookingResponseDto();
        response.setBookingId(confirmedBooking.getBookingId());
        response.setUserId(userId);
        response.setFlightId(passengers.get(0).getBookingSeat().getSeat().getFlight().getFlightId());
        response.setBookingDate(confirmedBooking.getBookingDate());
        response.setBookingStatus(confirmedBooking.getBookingStatus());
        response.setTotalAmount(confirmedBooking.getTotalAmount());
        
        return response;
    }
    
    @Override
    @Transactional
    public void addPassengerDetails(Long bookingId,List<PassengerRequestDto> requests,Long userId) {

        // 1. Find booking
        Booking booking = bookingRepository.findById(bookingId).orElseThrow(() ->new IllegalArgumentException("Booking does not exist"));

        // 2. Verify booking belongs to logged-in user
        if (!booking.getUser().getUserId().equals(userId)) {
            throw new IllegalStateException(
                    "This booking does not belong to this user");
        }

        // 3. Booking must still be PENDING
        if (booking.getBookingStatus() != BookingStatus.PENDING) {
            throw new IllegalStateException(
                    "Booking is not in PENDING state");
        }

        // 4. Get all seats selected for this booking
        List<BookingSeat> bookingSeats =bookingSeatRepository.findByBookingBookingId(bookingId);

        // 5. Number of passengers must match number of seats
        if (requests.size() != bookingSeats.size()) {
            throw new IllegalArgumentException(
                    "Number of passengers must match number of selected seats");
        }

        // 6. Prevent duplicate bookingSeatId in request
        Set<Long> uniqueBookingSeatIds = new HashSet<>();

        List<Passenger> passengers = new ArrayList<>();

        // 7. Validate and create passengers
        for (PassengerRequestDto request : requests) {

            Long bookingSeatId = request.getBookingSeatId();

            // 7a. Prevent duplicate seat assignment
            if (!uniqueBookingSeatIds.add(bookingSeatId)) {
                throw new IllegalArgumentException(
                        "Same seat cannot be assigned to multiple passengers");
            }

            // 7b. Verify that BookingSeat belongs to this Booking
            BookingSeat bookingSeat=bookingSeatRepository.findByBookingBookingIdAndBookingSeatId(bookingId,bookingSeatId).orElseThrow(() ->new IllegalArgumentException("Booking seat does not belong to this booking"));

            // 7c. Check whether passenger details already exist
            if (passengerRepository.existsByBookingSeatBookingSeatId(bookingSeatId)) {

                throw new IllegalStateException("Passenger details already exist for booking seat "+ bookingSeatId);
            }

            // 7d. Create Passenger
            Passenger passenger = new Passenger();

            passenger.setFirstName(request.getFirstName());
            passenger.setLastName(request.getLastName());
            passenger.setAge(request.getAge());
            passenger.setGender(request.getGender());

            // 7e. Associate passenger with booking
            passenger.setBooking(booking);

            // 7f. Associate passenger with BookingSeat
            passenger.setBookingSeat(bookingSeat);

            passengers.add(passenger);
        }

        // 8. Save all passengers
        passengerRepository.saveAll(passengers);
    }

	@Override
	public BookingDetailsResponseDto getBookingDetails(Long bookingId,Long userId,boolean isAdmin) {
		Booking booking=bookingRepository.findById(bookingId).orElseThrow(() -> new IllegalArgumentException("booking does not exists"));
		if (!isAdmin && !booking.getUser().getUserId().equals(userId)) {
			throw new AccessDeniedException("This booking does not belong to this user");
		}
		List<BookingSeat> bookingSeats=bookingSeatRepository.findByBookingBookingId(bookingId);
		if(bookingSeats.isEmpty()) throw new IllegalStateException("this booking does not contains any seats");
		List<Passenger> passengers=passengerRepository.findByBookingBookingId(bookingId);
		List<BookingSeatResponseDto> bookingSeatsResponse=new ArrayList<>();
		for(BookingSeat bookingseat:bookingSeats) {
			BookingSeatResponseDto response=new BookingSeatResponseDto();
			response.setBookingSeatId(bookingseat.getBookingSeatId());
			response.setSeatId(bookingseat.getSeat().getSeatId());
			response.setSeatNumber(bookingseat.getSeat().getSeatNumber());
			bookingSeatsResponse.add(response);
		}
		List<PassengerResponseDto> passengerList=new ArrayList<>();
		for(Passenger passenger:passengers) {
			PassengerResponseDto response=new PassengerResponseDto();
			response.setAge(passenger.getAge());
			response.setBookingSeatId(passenger.getBookingSeat().getBookingSeatId());
			response.setFirstName(passenger.getFirstName());
			response.setLastName(passenger.getLastName());
			response.setGender(passenger.getGender());
			response.setPassengerId(passenger.getPassengerId());
			passengerList.add(response);
		}
		
		BookingDetailsResponseDto response=new BookingDetailsResponseDto();
		response.setBookingDate(booking.getBookingDate());
		response.setBookingId(bookingId);
		response.setBookingStatus(booking.getBookingStatus());
		response.setPassengers(passengerList);
		response.setSeats(bookingSeatsResponse);
		response.setTotalAmount(booking.getTotalAmount());
		response.setFlightId(booking.getFlight().getFlightId());
		return response;
	}

	@Override
	public Page<BookingHistoryResponseDto> getMyBookings(Long userId,Pageable pageable) {
	    Page<Booking> bookings =bookingRepository.findByUserUserId(userId, pageable);
	    return bookings.map(booking -> {
	        BookingHistoryResponseDto response =new BookingHistoryResponseDto();
	        response.setBookingId(booking.getBookingId());
	        response.setBookingStatus(booking.getBookingStatus());
	        response.setBookingDate(booking.getBookingDate());
	        response.setTotalAmount(booking.getTotalAmount());
	        response.setFlightId(booking.getFlight().getFlightId());
	        response.setFlightNumber(booking.getFlight().getFlightNumber());
	        response.setAirlineName(booking.getFlight().getAirline().getAirlineName());
	        response.setSourceAirportName(booking.getFlight().getSourceAirport().getAirportName());
	        response.setSourceIataCode(booking.getFlight().getSourceAirport().getIataCode());
	        response.setDestinationAirportName(booking.getFlight().getDestinationAirport().getAirportName());
	        response.setDestinationIataCode(booking.getFlight().getDestinationAirport().getIataCode());
	        response.setDepartureTime(booking.getFlight().getDepartureTime());
	        response.setArrivalTime(booking.getFlight().getArrivalTime());
	        return response;
	    });
	}

	@Override
	public Page<AdminBookingResponseDto> getAllBookingsForAdmin(BookingStatus status,Long flightId,Long userId,Pageable pageable) {
	    Page<Booking> bookings =bookingRepository.findBookingsForAdmin(status,flightId,userId,pageable);
	    return bookings.map(booking -> {
	        AdminBookingResponseDto response =new AdminBookingResponseDto();
	        response.setBookingId(booking.getBookingId());
	        response.setUserId(booking.getUser().getUserId());
	        response.setFlightId(booking.getFlight().getFlightId());
	        response.setBookingDate(booking.getBookingDate());
	        response.setBookingStatus(booking.getBookingStatus());
	        response.setTotalAmount(booking.getTotalAmount());
	        return response;
	    });
	}
	
	@Override
	@Transactional
	public void cancelBookingByAdmin(Long bookingId) {

	    // your implementation
		Booking booking=bookingRepository.findById(bookingId).orElseThrow(() -> new IllegalArgumentException("booking does not exist"));
		if(booking.getBookingStatus()!=BookingStatus.PENDING) throw new IllegalArgumentException("only pending bookings can be cancelled");
		List<BookingSeat> bookingSeats=bookingSeatRepository.findByBookingBookingId(bookingId);
		List<Seat> seatsToRelease=new ArrayList<>();
		for(BookingSeat bookingSeat:bookingSeats) {
			Seat seat=bookingSeat.getSeat();
			seat.setStatus(SeatStatus.AVAILABLE);
			seatsToRelease.add(seat);
			seatHoldService.releaseSeat(booking.getFlight().getFlightId(), seat.getSeatId());
		}
		seatRepository.saveAll(seatsToRelease);
		booking.setBookingStatus(BookingStatus.CANCELLED);
		bookingRepository.save(booking);
	}

	@Transactional
	@Override
	public void cancelBooking(Long bookingId, Long userId) {

	    // 1. Find booking
	    Booking booking = bookingRepository.findById(bookingId).orElseThrow(() ->new BookingNotFoundException("Booking does not exist"));

	    // 2. Verify ownership
	    if (!booking.getUser().getUserId().equals(userId)) {
	        throw new IllegalStateException("Booking does not belong to this user");
	    }

	    // 3. Flight must not have departed
	    if (!booking.getFlight().getDepartureTime().isAfter(LocalDateTime.now())) {
	        throw new IllegalStateException("Booking cannot be cancelled after flight departure");
	    }

	    // 4. Only PENDING or CONFIRMED bookings can be cancelled
	    if (booking.getBookingStatus() == BookingStatus.CANCELLED) {
	        throw new IllegalStateException("Only PENDING or CONFIRMED bookings can be cancelled");
	    }

	    // 5. Get booking seats
	    List<BookingSeat> bookingSeats =bookingSeatRepository.findByBookingBookingId(bookingId);

	    List<Seat> seatsToUpdate = new ArrayList<>();

	    // 6. Release seats
	    for (BookingSeat bookingSeat : bookingSeats) {

	        Seat seat = bookingSeat.getSeat();

	        // Release Redis hold only if this user owns it
	        boolean heldByUser =seatHoldService.isSeatHeldByUser(seat.getFlight().getFlightId(),seat.getSeatId(),userId);
	        if (heldByUser) {
	            seatHoldService.releaseSeat(seat.getFlight().getFlightId(),seat.getSeatId());
	        }

	        // Make seat available
	        if (seat.getStatus() == SeatStatus.RESERVED ||
	            seat.getStatus() == SeatStatus.BOOKED) {

	            seat.setStatus(SeatStatus.AVAILABLE);
	            seatsToUpdate.add(seat);
	        }
	    }

	    // 7. Save seats
	    if (!seatsToUpdate.isEmpty()) {
	        seatRepository.saveAll(seatsToUpdate);
	    }
	    // 8. Cancel booking
	    booking.setBookingStatus(BookingStatus.CANCELLED);

	    bookingRepository.save(booking);
	}
}