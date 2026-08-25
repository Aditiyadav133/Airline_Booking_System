package com.airline.system.airline_booking_system.Repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.airline.system.airline_booking_system.entity.User;

@Repository
public interface UserRepository extends JpaRepository<User,Long>{
	
	Optional<User> findByEmail(String email);

	boolean existsByEmail(String email);
	
	boolean existsByPhoneNumber(String phoneNumber);
	
	@Query("""
			SELECT COUNT(u) > 0
			FROM User u
			WHERE u.phoneNumber = :phoneNumber
			AND u.userId <> :userId
			""")
	boolean existsByPhoneNumberExcludingUser(
			        String phoneNumber,
			        Long userId);
}
