package com.airline.system.airline_booking_system.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.airline.system.airline_booking_system.entity.Flight;
import com.airline.system.airline_booking_system.enums.FlightStatus;

@Repository
public interface FlightRepository extends JpaRepository<Flight, Long>{
	
	@Query("Select COUNT(f)>0 FROM Flight f WHERE f.aircraft.aircraftId=:aircraftId AND f.departureTime<=:arrivalTime AND f.arrivalTime>=:departureTime")
	boolean existsOverlappingFlight(Long aircraftId,LocalDateTime departureTime,LocalDateTime arrivalTime);
	
	@Query("Select COUNT(f)>0 FROM Flight f WHERE f.aircraft.aircraftId=:aircraftId AND f.departureTime<=:arrivalTime AND f.arrivalTime>=:departureTime AND f.flightId!=:flightId")
	boolean existsOverlappingFlightExcludingFlight(Long aircraftId,LocalDateTime departureTime,LocalDateTime arrivalTime,Long flightId);
	boolean existsByAirlineAirlineId(Long airlineId);
	boolean existsByAircraftAircraftId(Long aircraftId);
	Optional<Flight> findByFlightNumber(String flightNumber);

	boolean existsByFlightNumber(String flightNumber);
	boolean existsBySourceAirportAirportId(Long airportId);
	
	boolean existsByDestinationAirportAirportId(Long airportId);
	
	@Query("""
		    SELECT f
		    FROM Flight f
		    WHERE f.sourceAirport.airportId = :sourceAirportId
		      AND f.destinationAirport.airportId = :destinationAirportId
		      AND f.departureTime >= :start
		      AND f.departureTime < :end
		      AND f.departureTime > :now
		      AND f.status IN :statuses
		""")
		List<Flight> searchFlights(
		        Long sourceAirportId,
		        Long destinationAirportId,
		        LocalDateTime start,
		        LocalDateTime end,
		        LocalDateTime now,
		        Set<FlightStatus> statuses);
}
