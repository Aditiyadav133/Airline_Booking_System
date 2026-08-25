package com.airline.system.airline_booking_system.service_impl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import com.airline.system.airline_booking_system.Repository.AircraftRepository;
import com.airline.system.airline_booking_system.Repository.AirlineRepository;
import com.airline.system.airline_booking_system.Repository.AirportRepository;
import com.airline.system.airline_booking_system.Repository.BookingRepository;
import com.airline.system.airline_booking_system.Repository.BookingSeatRepository;
import com.airline.system.airline_booking_system.Repository.FlightRepository;
import com.airline.system.airline_booking_system.Repository.SeatRepository;
import com.airline.system.airline_booking_system.dto.CreateFlightRequestDto;
import com.airline.system.airline_booking_system.dto.FlightResponseDto;
import com.airline.system.airline_booking_system.dto.FlightSearchResponseDto;
import com.airline.system.airline_booking_system.dto.UpdateFlightRequestDto;
import com.airline.system.airline_booking_system.entity.Aircraft;
import com.airline.system.airline_booking_system.entity.Airline;
import com.airline.system.airline_booking_system.entity.Airport;
import com.airline.system.airline_booking_system.entity.Booking;
import com.airline.system.airline_booking_system.entity.BookingSeat;
import com.airline.system.airline_booking_system.entity.Flight;
import com.airline.system.airline_booking_system.entity.Seat;
import com.airline.system.airline_booking_system.enums.BookingStatus;
import com.airline.system.airline_booking_system.enums.FlightStatus;
import com.airline.system.airline_booking_system.enums.SeatStatus;
import com.airline.system.airline_booking_system.exception.AircraftAirlineMismatchException;
import com.airline.system.airline_booking_system.exception.AircraftNotFoundException;
import com.airline.system.airline_booking_system.exception.AircraftUnavailableException;
import com.airline.system.airline_booking_system.exception.AirlineNotFoundException;
import com.airline.system.airline_booking_system.exception.AirportNotFoundException;
import com.airline.system.airline_booking_system.exception.FlightAlreadyCancelledException;
import com.airline.system.airline_booking_system.exception.FlightAlreadyExistsException;
import com.airline.system.airline_booking_system.exception.FlightCancelException;
import com.airline.system.airline_booking_system.exception.FlightCancellationException;
import com.airline.system.airline_booking_system.exception.FlightDeletionException;
import com.airline.system.airline_booking_system.exception.FlightNotFoundException;
import com.airline.system.airline_booking_system.exception.FlightOverlapException;
import com.airline.system.airline_booking_system.exception.InvalidFlightTimingException;
import com.airline.system.airline_booking_system.exception.SameAirportException;
import com.airline.system.airline_booking_system.service.FlightService;
import com.airline.system.airline_booking_system.service.SeatService;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FlightServiceImplementation implements FlightService{
	private final FlightRepository flightRepository;
	private final AirlineRepository airlineRepository;
	private final AircraftRepository aircraftRepository;
	private final AirportRepository airportRepository;
	private final SeatService seatService;
	private final SeatHoldService seatHoldService;
	private final BookingSeatRepository bookingSeatRepository;
	private final BookingRepository bookingRepository;
	private final SeatRepository seatRepository;
	private final ModelMapper modelMapper;
	
	@Override
	@Transactional
	public FlightResponseDto addFlight(CreateFlightRequestDto request) {
		if(flightRepository.existsByFlightNumber(request.getFlightNumber())) throw new FlightAlreadyExistsException("Flight already exists");
		Airline airline = airlineRepository.findById(request.getAirlineId()).orElseThrow(() -> new AirlineNotFoundException("Airline does not exist."));
		Aircraft aircraft=aircraftRepository.findById(request.getAircraftId()).orElseThrow(() -> new AircraftNotFoundException("aircraft does not exists"));
		validateAirlineAndAircraft(airline,aircraft);
		Airport sourceAirport=airportRepository.findById(request.getSourceAirportId()).orElseThrow(() -> new AirportNotFoundException("source airport does not exists"));
		Airport destinationAirport=airportRepository.findById(request.getDestinationAirportId()).orElseThrow(() ->  new AirportNotFoundException("destination airport does not exists"));
		validateSourceAndDestination(sourceAirport,destinationAirport);
		if (!request.getDepartureTime().isBefore(request.getArrivalTime())) {
		    throw new FlightOverlapException(
		        "Departure time must be before arrival time");
		}
		validateAircraftAvailability(request.getAircraftId(),request.getDepartureTime(),request.getArrivalTime());
		 Flight flight = new Flight();
		 flight.setFlightNumber(request.getFlightNumber());
		flight.setDepartureTime(request.getDepartureTime());
		flight.setArrivalTime(request.getArrivalTime());
		flight.setBasePrice(request.getBasePrice());
		flight.setAirline(airline);
		flight.setAircraft(aircraft);
		flight.setSourceAirport(sourceAirport);
		flight.setDestinationAirport(destinationAirport);
		flight.setCapacity(aircraft.getCapacity());
		flight.setStatus(FlightStatus.SCHEDULED);
		Flight newFlight=flightRepository.save(flight);
		seatService.generateSeatsForFlight(newFlight);
		return convertToResponsedto(newFlight);
	}
	
	private FlightResponseDto convertToResponsedto(Flight flight) {
		FlightResponseDto response=modelMapper.map(flight, FlightResponseDto.class);
		response.setAirlineId(flight.getAirline().getAirlineId());
		response.setAirlineName(flight.getAirline().getAirlineName());
		response.setAircraftId(flight.getAircraft().getAircraftId());
		response.setRegistrationNumber(flight.getAircraft().getRegistrationNumber());
		response.setAircraftModel(flight.getAircraft().getModel());
		response.setSourceAirportId(flight.getSourceAirport().getAirportId());
		response.setSourceAirportName(flight.getSourceAirport().getAirportName());
		response.setSourceIataCode(flight.getSourceAirport().getIataCode());
		response.setDestinationAirportId(flight.getDestinationAirport().getAirportId());
		response.setDestinationAirportName(flight.getDestinationAirport().getAirportName());
		response.setDestinationIataCode(flight.getDestinationAirport().getIataCode());
		return response;
	}
	
	private void validateAirlineAndAircraft(Airline airline, Aircraft aircraft) {
		if(!aircraft.getAirline().getAirlineId().equals(airline.getAirlineId())) throw new AircraftAirlineMismatchException("aircraft does not belong to this specific airline");
	}
	
	private void validateAircraftAvailability(Long aircraftId,LocalDateTime departure,LocalDateTime arrival) { 
		if(flightRepository.existsOverlappingFlight(aircraftId,departure, arrival)) throw new RuntimeException("Aircraft already has another flight during this time.");
	}
	
	private void validateSourceAndDestination(Airport source, Airport destination) { 
		if(source.getAirportId().equals(destination.getAirportId())) throw new SameAirportException("source and destination airport should be different");
	}
	
	private void validateFlightTiming(LocalDateTime departure, LocalDateTime arrival) {
	    if (!arrival.isAfter(departure)) {
	        throw new InvalidFlightTimingException("Arrival time must be after departure time.");
	    }
	}
	
	@Override
	public List<FlightResponseDto> getAllFlights() {
		    return flightRepository.findAll()
		            .stream()
		            .map(this::convertToResponsedto)
		            .toList();
	}

	@Override
	public FlightResponseDto getFlightById(Long id) {
		Flight flight=flightRepository.findById(id).orElseThrow(() -> new FlightNotFoundException("flight does not exists"));
		return convertToResponsedto(flight);
	}

	@Override
	public FlightResponseDto getFlightByFlightNumber(String flightNumber) {
		Flight flight=flightRepository.findByFlightNumber(flightNumber).orElseThrow(() -> new FlightNotFoundException("flight does not exists"));
		return convertToResponsedto(flight);
	}

	@Override
	public FlightResponseDto updateFlight(Long id, UpdateFlightRequestDto request) {
	    Flight flight = flightRepository.findById(id).orElseThrow(() -> new FlightNotFoundException("Flight does not exist"));

	    Aircraft aircraft = aircraftRepository.findById(request.getAircraftId()).orElseThrow(() -> new AircraftNotFoundException("Aircraft does not exist"));

	    Airport sourceAirport = airportRepository.findById(request.getSourceAirportId()).orElseThrow(() -> new AirportNotFoundException("Source airport does not exist"));

	    Airport destinationAirport = airportRepository.findById(request.getDestinationAirportId()).orElseThrow(() -> new AirportNotFoundException("Destination airport does not exist"));

	    validateSourceAndDestination(sourceAirport, destinationAirport);
	    
	    validateFlightTiming(request.getDepartureTime(), request.getArrivalTime());
	    
	    boolean scheduleChanged =
	            !flight.getAircraft().getAircraftId().equals(request.getAircraftId())
	            || !flight.getDepartureTime().equals(request.getDepartureTime())
	            || !flight.getArrivalTime().equals(request.getArrivalTime());

	    if (scheduleChanged &&
	            flightRepository.existsOverlappingFlightExcludingFlight(
	                    request.getAircraftId(),
	                    request.getDepartureTime(),
	                    request.getArrivalTime(),
	                    id)) {

	        throw new AircraftUnavailableException(
	                "Aircraft is already assigned to another flight during this time.");
	    }

	    flight.setAircraft(aircraft);
	    flight.setSourceAirport(sourceAirport);
	    flight.setDestinationAirport(destinationAirport);
	    flight.setDepartureTime(request.getDepartureTime());
	    flight.setArrivalTime(request.getArrivalTime());
	    flight.setBasePrice(request.getBasePrice());
	    flight.setStatus(request.getStatus());
	    Flight updatedFlight=flightRepository.save(flight);
	    return convertToResponsedto(updatedFlight);
	}

	@Override
	@Transactional
	public void deleteFlight(Long id) {

	    // 1. Find flight
	    Flight flight = flightRepository.findById(id)
	            .orElseThrow(() ->
	                    new FlightNotFoundException("Flight does not exist"));

	    // 2. Check whether any booking exists
	    if (bookingRepository.existsByFlightFlightId(id)) {
	        throw new FlightDeletionException(
	                "Flight cannot be deleted because bookings exist for this flight"
	        );
	    }

	    // 3. Delete flight
	    flightRepository.delete(flight);
	}
	
	@Override
	public List<FlightSearchResponseDto> searchFlights(
	        String sourceAirportCode,
	        String destinationAirportCode,
	        LocalDate departureDate) {

	    // 1. Find source airport
	    Airport sourceAirport = airportRepository
	            .findByIataCode(sourceAirportCode)
	            .orElseThrow(() ->
	                    new AirportNotFoundException(
	                            "Source airport not found: " + sourceAirportCode));

	    // 2. Find destination airport
	    Airport destinationAirport = airportRepository
	            .findByIataCode(destinationAirportCode)
	            .orElseThrow(() ->
	                    new AirportNotFoundException(
	                            "Destination airport not found: " + destinationAirportCode));

	    // 3. Make sure source and destination are different
	    if (sourceAirport.getAirportId()
	            .equals(destinationAirport.getAirportId())) {

	        throw new SameAirportException(
	                "Source and destination airport cannot be same");
	    }

	    // 4. Date range
	    LocalDateTime start = departureDate.atStartOfDay();
	    LocalDateTime end = departureDate.plusDays(1).atStartOfDay();

	    // 5. Current time
	    LocalDateTime now = LocalDateTime.now();

	    // 6. Flights that can be searched
	    Set<FlightStatus> statuses = EnumSet.of(
	            FlightStatus.SCHEDULED,
	            FlightStatus.DELAYED
	    );

	    // 7. Search flights
	    List<Flight> flights = flightRepository.searchFlights(
	            sourceAirport.getAirportId(),
	            destinationAirport.getAirportId(),
	            start,
	            end,
	            now,
	            statuses
	    );

	    // 8. Convert entity -> search response DTO
	    return flights.stream()
	            .map(this::convertToFlightSearchResponseDto)
	            .toList();
	}
	
	private FlightSearchResponseDto convertToFlightSearchResponseDto(
	        Flight flight) {

	    FlightSearchResponseDto dto = new FlightSearchResponseDto();
	    dto.setFlightId(flight.getFlightId());
	    
	    dto.setFlightNumber(flight.getFlightNumber());

	    dto.setAirlineName(flight.getAirline().getAirlineName());

	    dto.setSourceAirportName(flight.getSourceAirport().getAirportName());

	    dto.setSourceIataCode(flight.getSourceAirport().getIataCode());

	    dto.setDestinationAirportName(flight.getDestinationAirport().getAirportName());

	    dto.setDestinationIataCode(flight.getDestinationAirport().getIataCode());

	    dto.setDepartureTime(flight.getDepartureTime());

	    dto.setArrivalTime(flight.getArrivalTime());

	    dto.setBasePrice(flight.getBasePrice());

	    dto.setStatus(flight.getStatus());

	    dto.setAvailableSeats(seatRepository.countByFlightFlightIdAndStatus(flight.getFlightId(), SeatStatus.AVAILABLE));

	    return dto;
	}

	@Override
	@Transactional
	public void cancelFlight(Long flightId) {
		Flight flight=flightRepository.findById(flightId).orElseThrow(() -> new FlightNotFoundException("flight does not exists"));
		if(flight.getDepartureTime().isBefore(LocalDateTime.now())) throw new FlightCancelException("flight cannot be cancelled");
		if(flight.getStatus()==FlightStatus.CANCELLED) throw new FlightCancelException("flight already cancelled");
		List<Booking> bookings=bookingRepository.findByFlight_FlightId(flightId);
		for(Booking booking: bookings) {
			if (booking.getBookingStatus() == BookingStatus.CANCELLED) continue;
			List<BookingSeat> bookingSeats=bookingSeatRepository.findByBookingBookingId(booking.getBookingId());
			List<Seat> seats=new ArrayList<>();
			List<Long> seatIds=new ArrayList<>();
			for(BookingSeat seat:bookingSeats) {
				Seat seat1=seat.getSeat();
				seatIds.add(seat1.getSeatId());
				seat1.setStatus(SeatStatus.AVAILABLE);
				seats.add(seat1);
			}
			seatHoldService.releaseSeats(flightId, seatIds);
			booking.setBookingStatus(BookingStatus.CANCELLED);
			seatRepository.saveAll(seats);
		}
		bookingRepository.saveAll(bookings);
		flight.setStatus(FlightStatus.CANCELLED);
		flightRepository.save(flight);
	}
}
