package com.airline.system.airline_booking_system.Security;

import java.time.Duration;

import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import com.airline.system.airline_booking_system.Repository.RefreshTokenRepository;
import com.airline.system.airline_booking_system.Repository.UserRepository;
import com.airline.system.airline_booking_system.dto.LoginRequestDto;
import com.airline.system.airline_booking_system.dto.LoginResponseDto;
import com.airline.system.airline_booking_system.entity.RefreshToken;
import com.airline.system.airline_booking_system.entity.User;
import com.airline.system.airline_booking_system.enums.Role;
import com.airline.system.airline_booking_system.exception.RefreshTokenTokenDoesNotExistsException;
import com.airline.system.airline_booking_system.service.AuthenticationService;
import com.airline.system.airline_booking_system.service.RefreshTokenService;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthenticationServiceImplementation implements AuthenticationService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final UserRepository userRepository;
    @Override
    public LoginResponseDto login(LoginRequestDto request,HttpServletResponse response) {

        Authentication authentication =
                authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                                request.getEmail(),
                                request.getPassword()));

        CustomUserDetails user =
                (CustomUserDetails) authentication.getPrincipal();

        String accessToken =
                jwtService.generateAccessToken(user);

        RefreshToken refreshToken =
                refreshTokenService.createOrUpdateRefreshToken(user.getUser());

        ResponseCookie cookie =
                ResponseCookie.from("refreshToken", refreshToken.getToken())
                        .httpOnly(true)
                        .secure(false) // true in production
                        .path("/api/auth")
                        .maxAge(Duration.ofDays(7))
                        .sameSite("Strict")
                        .build();

        response.addHeader(
                HttpHeaders.SET_COOKIE,
                cookie.toString());

        return new LoginResponseDto(
                accessToken,
                "Bearer");
    }
    
    @Override
    public LoginResponseDto refreshAccessToken(HttpServletRequest request) {

        Cookie[] cookies = request.getCookies();

        String refreshToken = null;

        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if ("refreshToken".equals(cookie.getName())) {
                    refreshToken = cookie.getValue();
                    break;
                }
            }
        }

        if (refreshToken == null) {
            throw new RefreshTokenTokenDoesNotExistsException("Refresh token not found.");
        }

        RefreshToken storedToken =
                refreshTokenService.verifyRefreshToken(refreshToken);

        String accessToken =
                jwtService.generateAccessToken(
                        new CustomUserDetails(storedToken.getUser()));

        return new LoginResponseDto(
                accessToken,
                "Bearer");
    }
    
    @Override
    @Transactional
    public void logout(HttpServletRequest request,HttpServletResponse response) {
    	Cookie[] cookies = request.getCookies();

        String refreshToken = null;

        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if ("refreshToken".equals(cookie.getName())) {
                    refreshToken = cookie.getValue();
                    break;
                }
            }
        }

        if (refreshToken == null) {
            throw new RefreshTokenTokenDoesNotExistsException("Refresh token not found.");
        }

        RefreshToken storedToken =
                refreshTokenService.verifyRefreshToken(refreshToken);
        refreshTokenService.deleteRefreshToken(storedToken.getUser());
        ResponseCookie cookie =
                ResponseCookie.from("refreshToken", "")
                        .httpOnly(true)
                        .secure(false)
                        .path("/api/auth")
                        .maxAge(0)
                        .sameSite("Strict")
                        .build();

        response.addHeader(
                HttpHeaders.SET_COOKIE,
                cookie.toString());
    }
    
}