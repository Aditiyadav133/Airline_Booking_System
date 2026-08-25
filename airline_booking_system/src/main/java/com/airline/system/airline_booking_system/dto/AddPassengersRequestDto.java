package com.airline.system.airline_booking_system.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

@Data
public class AddPassengersRequestDto {

    @NotEmpty
    @Valid
    private List<PassengerRequestDto> passengers;
}