package com.airline.system.airline_booking_system.service;

import java.util.List;

import com.airline.system.airline_booking_system.dto.AdminBookingResponseDto;
import com.airline.system.airline_booking_system.dto.BookingDetailsResponseDto;
import com.airline.system.airline_booking_system.dto.BookingHistoryResponseDto;
import com.airline.system.airline_booking_system.dto.BookingResponseDto;
import com.airline.system.airline_booking_system.dto.CreateBookingRequestDto;
import com.airline.system.airline_booking_system.dto.PassengerRequestDto;
import com.airline.system.airline_booking_system.enums.BookingStatus;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
public interface BookingService {

    BookingResponseDto createBooking(CreateBookingRequestDto request,Long userId);
    
    BookingResponseDto confirmBooking(Long bookingId, Long userId);
    
    void addPassengerDetails(Long bookingId,List<PassengerRequestDto> requests,Long userId);
    
    BookingDetailsResponseDto getBookingDetails(Long bookingId,Long userId,boolean isAdmin);
    
    Page<BookingHistoryResponseDto> getMyBookings(Long userId,Pageable pageable);
    
    Page<AdminBookingResponseDto> getAllBookingsForAdmin(BookingStatus status,Long flightId,Long userId,Pageable pageable);
    
    void cancelBooking(Long bookingId, Long userId);
    
    void cancelBookingByAdmin(Long bookingId);
}