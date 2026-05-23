package com.roomify.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.roomify.entity.Hotel;

@Repository
public interface HotelRepository extends JpaRepository<Hotel, Long> {

	Hotel findByName(String name);

	List<Hotel> findByLocationContainingIgnoreCase(String location);
	
	@Query(value = """
			SELECT * FROM hotel 
			WHERE REPLACE(REPLACE(LOWER(location), ' ', ''), ',', '') 
			LIKE CONCAT('%', :location, '%')
			""", nativeQuery = true)
			List<Hotel> searchByLocation(@Param("location") String location);

	@Query("SELECT h FROM Hotel h WHERE " +
		       "LOWER(h.city) LIKE %:keyword% OR " +
		       "LOWER(h.address) LIKE %:keyword%")
		List<Hotel> searchByKeyword(@Param("keyword") String keyword);
}