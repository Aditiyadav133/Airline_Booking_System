package com.airline.system.airline_booking_system.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class Airport {
	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private Long airportId;
	@NotBlank
	private String airportName;
	@NotBlank
	private String city;
	@NotBlank
	private String state;
	@NotBlank
	private String country;
	@Column(nullable=false,unique=true, length=3)
	private String iataCode;
	@NotNull
	@Min(1)
	private  Integer terminalCount;
	public Airport(String airportName, String city,String state, String country, String iataCode, Integer terminalCount) {
		this.airportName=airportName;
		this.city=city;
		this.state=state;
		this.country=country;
		this.iataCode=iataCode;
		this.terminalCount=terminalCount;
		
	}
	public Airport(String airportName, String city,String state, String country, Integer terminalCount) {
		this.airportName=airportName;
		this.city=city;
		this.state=state;
		this.country=country;
		this.terminalCount=terminalCount;
		
	}
}
