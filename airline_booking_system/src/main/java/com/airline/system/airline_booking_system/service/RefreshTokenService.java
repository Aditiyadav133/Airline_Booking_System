package com.airline.system.airline_booking_system.service;

import com.airline.system.airline_booking_system.entity.RefreshToken;
import com.airline.system.airline_booking_system.entity.User;

public interface RefreshTokenService {

    RefreshToken createOrUpdateRefreshToken(User user);

    RefreshToken verifyRefreshToken(String token);

    void deleteRefreshToken(User user);
}