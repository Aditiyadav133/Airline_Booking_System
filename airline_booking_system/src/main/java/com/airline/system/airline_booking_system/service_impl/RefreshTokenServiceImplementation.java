package com.airline.system.airline_booking_system.service_impl;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.airline.system.airline_booking_system.Repository.RefreshTokenRepository;
import com.airline.system.airline_booking_system.Security.CustomUserDetails;
import com.airline.system.airline_booking_system.Security.JwtService;
import com.airline.system.airline_booking_system.entity.RefreshToken;
import com.airline.system.airline_booking_system.entity.User;
import com.airline.system.airline_booking_system.exception.RefreshTokenExpiredException;
import com.airline.system.airline_booking_system.exception.RefreshTokenRevokedException;
import com.airline.system.airline_booking_system.exception.RefreshTokenTokenDoesNotExistsException;
import com.airline.system.airline_booking_system.service.RefreshTokenService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RefreshTokenServiceImplementation implements RefreshTokenService{
	
	private final RefreshTokenRepository refreshTokenRepository;
	private final JwtService jwtService;
	
	@Value("${jwt.refresh-token-expiration}")
	private long refreshTokenExpiration;
	
	@Override
	public RefreshToken createOrUpdateRefreshToken(User user) {
		RefreshToken token = refreshTokenRepository
		        .findByUser(user)
		        .orElse(new RefreshToken());
		token.setUser(user);
		token.setToken(jwtService.generateRefreshToken(new CustomUserDetails(user)));
		token.setRevoked(false);
		token.setExpiryDate(LocalDateTime.now().plus(Duration.ofMillis(refreshTokenExpiration)));
		refreshTokenRepository.save(token);
		return token;
	}

	@Override
	public RefreshToken verifyRefreshToken(String token) {
		RefreshToken refreshToken=refreshTokenRepository.findByToken(token).orElseThrow(() -> new RefreshTokenTokenDoesNotExistsException("refresh token does not exists"));

		if (refreshToken.isRevoked()) {
			refreshTokenRepository.delete(refreshToken);
		    throw new RefreshTokenRevokedException("refresh token revoked");
		}

		if (refreshToken.getExpiryDate().isBefore(LocalDateTime.now())) {
			refreshTokenRepository.delete(refreshToken);
		    throw new RefreshTokenExpiredException("refrsh token expired");
		}
		return refreshToken;
	}

	@Override
	public void deleteRefreshToken(User user) {
		RefreshToken token=refreshTokenRepository.findByUser(user).orElseThrow(() -> new RefreshTokenTokenDoesNotExistsException("refresh token does not exists"));
		refreshTokenRepository.deleteByUser(user);
	}

}
