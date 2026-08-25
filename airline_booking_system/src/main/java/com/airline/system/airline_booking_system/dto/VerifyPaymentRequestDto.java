package com.airline.system.airline_booking_system.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class VerifyPaymentRequestDto {

    @NotBlank
    private String razorpayPaymentId;

    @NotBlank
    private String razorpaySignature;
}