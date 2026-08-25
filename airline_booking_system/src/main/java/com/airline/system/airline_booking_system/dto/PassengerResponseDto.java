package com.airline.system.airline_booking_system.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class PassengerResponseDto {

    private Long passengerId;

    private String firstName;

    private String lastName;

    private Integer age;

    private String gender;

    private Long bookingSeatId;
}