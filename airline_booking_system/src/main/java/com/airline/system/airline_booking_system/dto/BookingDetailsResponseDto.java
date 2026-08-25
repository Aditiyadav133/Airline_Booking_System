package com.airline.system.airline_booking_system.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import com.airline.system.airline_booking_system.enums.BookingStatus;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class BookingDetailsResponseDto {
	
	private Long bookingId;
	private BookingStatus bookingStatus;
	private LocalDate bookingDate;
	private BigDecimal totalAmount;
	private Long flightId;
	private List<BookingSeatResponseDto> seats;
	private List<PassengerResponseDto> passengers;
}
