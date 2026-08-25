package com.airline.system.airline_booking_system.dto;

import java.util.List;


import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateBookingRequestDto {

    @NotNull
    private Long flightId;

    @NotEmpty
    private List<Long> seatIds;
}