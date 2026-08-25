package com.airline.system.airline_booking_system.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Airline {
	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private Long airlineId;
	
	@Column(unique=true,nullable=false)
	private String airlineName;
	
	@Column(unique=true,nullable=false,length=2)
	private String airlineCode;
	
	@Column(nullable=false)
	private String country;
	@Column(unique=true,nullable=false)
	private String email;
	private String logoUrl;
	
	Airline(String airlineName, String airlineCode,String country,String email,String logoUrl){
		this.airlineName=airlineName;
		this.airlineCode=airlineCode;
		this.country=country;
		this.email=email;
		this.logoUrl=logoUrl;
	}
}
