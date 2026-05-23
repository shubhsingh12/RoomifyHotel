package com.roomify.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.roomify.entity.Room;

@Repository
public interface RoomRepository extends JpaRepository<Room, Long> {


	List<Room> deleteAllByHotelId(Long id);

	List<Room> findAllByHotelId(Long id);
	
	

}
