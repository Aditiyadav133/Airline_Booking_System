package com.airline.system.airline_booking_system.exception;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
	
	@ExceptionHandler(AirportNotFoundException.class)
	public ResponseEntity<ApiError> handleAirportNotFoundException(AirportNotFoundException ex){
		ApiError apierror=new ApiError("Airport not found :"+ex.getMessage(),HttpStatus.NOT_FOUND);
		return new ResponseEntity<>(apierror,apierror.getErrorCode());
	}
	
	@ExceptionHandler(AirportAlreadyExistsException.class)
	public ResponseEntity<ApiError> handleAirportAlreadyExistsException(AirportAlreadyExistsException ex){
		ApiError apierror=new ApiError("Airport already exists :"+ex.getMessage(),HttpStatus.CONFLICT);
		return new ResponseEntity<>(apierror,apierror.getErrorCode());
	}
	
	@ExceptionHandler(AirlineAlreadyExistsException.class)
	public ResponseEntity<ApiError> handleAirlineAlreadyExistsException(AirlineAlreadyExistsException ex){
		ApiError apierror=new ApiError("Airline already exists :"+ex.getMessage(),HttpStatus.CONFLICT);
		return new ResponseEntity<>(apierror,apierror.getErrorCode());
	}
	
	@ExceptionHandler(AirlineNotFoundException.class)
	public ResponseEntity<ApiError> handleAirlineNotFoundException(AirlineNotFoundException ex){
		ApiError apierror=new ApiError("Airline not found :"+ex.getMessage(),HttpStatus.NOT_FOUND);
		return new ResponseEntity<>(apierror,apierror.getErrorCode());
	}
	
	@ExceptionHandler(AircraftAlreadyExistsException.class)
	public ResponseEntity<ApiError> handleAircraftAlreadyExistsException(AircraftAlreadyExistsException ex){
		ApiError apierror=new ApiError("Aircraft already exists :"+ex.getMessage(),HttpStatus.CONFLICT);
		return new ResponseEntity<>(apierror,apierror.getErrorCode());
	}
	
	@ExceptionHandler(AircraftNotFoundException.class)
	public ResponseEntity<ApiError> AircraftNotFoundException(AircraftNotFoundException ex){
		ApiError apierror=new ApiError("Aircraft not found :"+ex.getMessage(),HttpStatus.NOT_FOUND);
		return new ResponseEntity<>(apierror,apierror.getErrorCode());
	}
	
	@ExceptionHandler(FlightAlreadyExistsException.class)
	public ResponseEntity<ApiError> handleFlightAlreadyExistsException(FlightAlreadyExistsException ex){
		ApiError apierror=new ApiError("Flight already exists :"+ex.getMessage(),HttpStatus.CONFLICT);
		return new ResponseEntity<>(apierror,apierror.getErrorCode());
	}
	
	@ExceptionHandler(FlightNotFoundException.class)
	public ResponseEntity<ApiError> handleFlightNotFoundException(FlightNotFoundException ex){
		ApiError apierror=new ApiError("Flight not found :"+ex.getMessage(),HttpStatus.NOT_FOUND);
		return new ResponseEntity<>(apierror,apierror.getErrorCode());
	}
	
	@ExceptionHandler(SameAirportException.class)
	public ResponseEntity<ApiError> handleSameAirportException(SameAirportException ex){
		ApiError apierror=new ApiError("Source and destination airport airport cannot be same :"+ex.getMessage(),HttpStatus.BAD_REQUEST);
		return new ResponseEntity<>(apierror,apierror.getErrorCode());
	}
	
	@ExceptionHandler(InvalidFlightTimingException.class)
	public ResponseEntity<ApiError> handleInvalidFlightTimingException(InvalidFlightTimingException ex){
		ApiError apierror=new ApiError("Invalid Flight timing :"+ex.getMessage(),HttpStatus.BAD_REQUEST);
		return new ResponseEntity<>(apierror,apierror.getErrorCode());
	}
	
	@ExceptionHandler(FlightOverlapException.class)
	public ResponseEntity<ApiError> handleFlightOverlapException(FlightOverlapException ex){
		ApiError apierror=new ApiError("Flight timings overlap :"+ex.getMessage(),HttpStatus.BAD_REQUEST);
		return new ResponseEntity<>(apierror,apierror.getErrorCode());
	}
	
	@ExceptionHandler(FlightCancellationException.class)
	public ResponseEntity<ApiError> handleFlightCancellationException(FlightCancellationException ex){
		ApiError apierror=new ApiError("Flight cannot be cancelled :"+ex.getMessage(),HttpStatus.CONFLICT);
		return new ResponseEntity<>(apierror,apierror.getErrorCode());
	}
	
	@ExceptionHandler(PaymentOrderCreationException.class)
	public ResponseEntity<ApiError> handlePaymentOrderCreationException(PaymentOrderCreationException ex){
		ApiError apierror=new ApiError(ex.getMessage(),HttpStatus.INTERNAL_SERVER_ERROR);
		return new ResponseEntity<>(apierror,apierror.getErrorCode());
	}
	
	@ExceptionHandler(RefreshTokenExpiredException.class)
	public ResponseEntity<ApiError> handleRefreshTokenExpiredException(RefreshTokenExpiredException ex){
		ApiError apierror=new ApiError(ex.getMessage(),HttpStatus.UNAUTHORIZED);
		return new ResponseEntity<>(apierror,apierror.getErrorCode());
	}
	
	@ExceptionHandler(RefreshTokenRevokedException.class)
	public ResponseEntity<ApiError> handleRefreshTokenRevokedException(RefreshTokenRevokedException ex){
		ApiError apierror=new ApiError(ex.getMessage(),HttpStatus.UNAUTHORIZED);
		return new ResponseEntity<>(apierror,apierror.getErrorCode());
	}
	
	@ExceptionHandler(FlightAlreadyCancelledException.class)
	public ResponseEntity<ApiError> handleFlightAlreadyCancelledException(FlightAlreadyCancelledException ex){
		ApiError apierror=new ApiError("Flight already cancelled :"+ex.getMessage(),HttpStatus.CONFLICT);
		return new ResponseEntity<>(apierror,apierror.getErrorCode());
	}
	
	@ExceptionHandler(AircraftUnavailableException.class)
	public ResponseEntity<ApiError> handleAircraftUnavailableException(AircraftUnavailableException ex){
		ApiError apierror=new ApiError("aircraft unavailable exception :"+ex.getMessage(),HttpStatus.NOT_FOUND);
		return new ResponseEntity<>(apierror,apierror.getErrorCode());
	}
	
	@ExceptionHandler(AircraftAirlineMismatchException.class)
	public ResponseEntity<ApiError> handleAircraftAirlineMismatchException(AircraftAirlineMismatchException ex){
		ApiError apierror=new ApiError("aircraft does not belong to this airline :"+ex.getMessage(),HttpStatus.CONFLICT);
		return new ResponseEntity<>(apierror,apierror.getErrorCode());
	}
	
	@ExceptionHandler(UserAlreadyExistsException.class)
	public ResponseEntity<ApiError> handleUserAlreadyExistsException(UserAlreadyExistsException ex){
		ApiError apierror=new ApiError("user already exsists :"+ex.getMessage(),HttpStatus.CONFLICT);
		return new ResponseEntity<>(apierror,apierror.getErrorCode());
	}
	
	@ExceptionHandler(UserNotFoundException.class)
	public ResponseEntity<ApiError> handleUserNotFoundException(UserNotFoundException ex){
		ApiError apierror=new ApiError("user not found :"+ex.getMessage(),HttpStatus.NOT_FOUND);
		return new ResponseEntity<>(apierror,apierror.getErrorCode());
	}
	
	@ExceptionHandler(BookingNotFoundException.class)
	public ResponseEntity<ApiError> handleBookingNotFoundException(BookingNotFoundException ex){
		ApiError apierror=new ApiError("booking not found :"+ex.getMessage(),HttpStatus.NOT_FOUND);
		return new ResponseEntity<>(apierror,apierror.getErrorCode());
	}
	
	@ExceptionHandler(UsernameNotFoundException.class)
	public ResponseEntity<ApiError> handleUsernameNotFoundException(UsernameNotFoundException ex){
		ApiError apierror=new ApiError("user not found :"+ex.getMessage(),HttpStatus.NOT_FOUND);
		return new ResponseEntity<>(apierror,apierror.getErrorCode());
	}
	
	@ExceptionHandler(ObjectOptimisticLockingFailureException.class)
	public ResponseEntity<ApiError> handleOptimisticLock(ObjectOptimisticLockingFailureException ex) {
	    return ResponseEntity.status(HttpStatus.CONFLICT).body(new ApiError("Booking was modified by another request. Please try again.",HttpStatus.CONFLICT));
	}
	
	@ExceptionHandler(AirlineDeletionException.class)
	public ResponseEntity<ApiError> handleAirlineDeletionException(AirlineDeletionException ex) {
	    return ResponseEntity.status(HttpStatus.CONFLICT).body(new ApiError("Airline cannot be deleted.",HttpStatus.CONFLICT));
	}
	
	@ExceptionHandler(AircraftDeletionException.class)
	public ResponseEntity<ApiError> handleAircraftDeletionException(AircraftDeletionException ex) {
	    return ResponseEntity.status(HttpStatus.CONFLICT).body(new ApiError("Aircraft cannot be deleted.",HttpStatus.CONFLICT));
	}
	
	@ExceptionHandler(AirportDeletionException.class)
	public ResponseEntity<ApiError> handleAirportDeletionException(AirportDeletionException ex) {
	    return ResponseEntity.status(HttpStatus.CONFLICT).body(new ApiError("Airport cannot be deleted.",HttpStatus.CONFLICT));
	}
	
	@ExceptionHandler(FlightCancelException.class)
	public ResponseEntity<ApiError> handleFlightCancelException(FlightCancelException ex) {
	    return ResponseEntity.status(HttpStatus.CONFLICT).body(new ApiError("Flight cannot be cancelled.",HttpStatus.CONFLICT));
	}
	
	@ExceptionHandler(SeatHoldServiceException.class)
	public ResponseEntity<ApiError> handleSeatHoldException(SeatHoldServiceException ex) {
	    ApiError apiError = new ApiError(ex.getMessage(),HttpStatus.CONFLICT);
	    return ResponseEntity.status(HttpStatus.CONFLICT).body(apiError);
	}
	
	@ExceptionHandler(BookingConflictException.class)
	public ResponseEntity<ApiError> handleBookingConflictException(BookingConflictException ex) {
	    ApiError apiError = new ApiError(ex.getMessage(),HttpStatus.CONFLICT);
	    return ResponseEntity.status(HttpStatus.CONFLICT).body(apiError);
	}
	
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<Map<String, String>> handleValidationException(MethodArgumentNotValidException ex) {
	    Map<String, String> errors = new HashMap<>();
	    ex.getBindingResult().getFieldErrors().forEach(error ->
	                    errors.put(error.getField(),error.getDefaultMessage()));
	    return ResponseEntity.badRequest().body(errors);
	}
	
	@ExceptionHandler(Exception.class)
	public ResponseEntity<ApiError> handleException(Exception ex) {
	    ApiError apiError = new ApiError("An unexpected error occurred",HttpStatus.INTERNAL_SERVER_ERROR);
	    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(apiError);
	}
}
