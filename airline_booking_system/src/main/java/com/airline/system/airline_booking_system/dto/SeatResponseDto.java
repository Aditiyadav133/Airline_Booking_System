package com.airline.system.airline_booking_system.dto;

import com.airline.system.airline_booking_system.enums.SeatStatus;

import lombok.Data;

@Data
public class SeatResponseDto {

    private Long seatId;
    private Long flightId;
    private String seatNumber;
    private SeatStatus status;
}