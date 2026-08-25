package com.airline.system.airline_booking_system.Security;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {
	
	@Value("${jwt.secret}")
	private String jwtSecretKey;
	
	@Value("${jwt.access-token-expiration}")
	private long accessTokenExpiration;

	@Value("${jwt.refresh-token-expiration}")
	private long refreshTokenExpiration;
	
	private SecretKey getSecretKey() {
		return Keys.hmacShaKeyFor(jwtSecretKey.getBytes(StandardCharsets.UTF_8));
	}
	
	public String generateAccessToken(CustomUserDetails userDetails) {
		return Jwts.builder().subject(userDetails.getUsername()).claim("userId",userDetails.getUser().getUserId()).claim("role", userDetails.getUser().getRole()).issuedAt(new Date()).expiration(new Date(System.currentTimeMillis()+accessTokenExpiration)).signWith(getSecretKey()).compact();
	}

	public String generateRefreshToken(UserDetails userDetails) {
		return Jwts.builder().subject(userDetails.getUsername()).issuedAt(new Date()).expiration(new Date(System.currentTimeMillis()+refreshTokenExpiration)).signWith(getSecretKey()).compact();
	}
	
	private Claims extractAllClaims(String token) {
		Claims claims=Jwts.parser().verifyWith(getSecretKey()).build().parseSignedClaims(token).getPayload();
		return claims;
	}
	public String extractUsername(String token){
		Claims claims=extractAllClaims(token);
		return claims.getSubject();
	}

	public boolean isTokenValid(String token, UserDetails userDetails) {
		return userDetails.getUsername().equals(extractUsername(token))
		        && !isTokenExpired(token);
	}

	public boolean isTokenExpired(String token) {
		Claims claims=extractAllClaims(token);
		return claims.getExpiration().before(new Date(System.currentTimeMillis()));
	}
	
}
