package com.roomify.service;

import java.io.IOException;
import java.nio.file.*;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.roomify.dto.RoomDto;
import com.roomify.entity.Hotel;
import com.roomify.entity.Room;
import com.roomify.repository.HotelRepository;
import com.roomify.repository.RoomRepository;
import com.roomify.response.ResponseApi;
import com.roomify.response.RoomResponse;
import com.roomify.roomtype.RoomType;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class RoomService {

    private final RoomRepository roomRepository;
    private final HotelRepository hotelRepository;

    private static final String UPLOAD_DIR = "uploads/";

    
    @Value("${app.base-url}")
    private String BASE_URL;

    
    public ResponseApi<RoomResponse> addRoom(RoomDto roomDto, MultipartFile img) throws IOException {

       
        Files.createDirectories(Paths.get(UPLOAD_DIR));

        
        String fileName = System.currentTimeMillis() + "_" + img.getOriginalFilename();

        Path filePath = Paths.get(UPLOAD_DIR, fileName);

        
        Files.copy(img.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        
        Hotel hotel = hotelRepository.findById(roomDto.getHotelId())
                .orElseThrow(() -> new RuntimeException("Hotel Not Found"));

      
        RoomType type = RoomType.valueOf(roomDto.getType().toUpperCase());

        
        Room room = Room.builder()
                .type(type)
                .hotel(hotel)
                .price(roomDto.getPrice())
                .capacity(roomDto.getCapacity())
                .imageUrl(BASE_URL + "/uploads/" + fileName)  
                .build();

        room = roomRepository.save(room);

        return ResponseApi.<RoomResponse>builder()
                .message("Room Added Successfully!")
                .success(true)
                .data(RoomResponse.builder()
                        
                        .type(room.getType().toString())
                        .price(room.getPrice())
                        .hotelName(hotel.getName())
                        .imageUrl(room.getImageUrl())
                        .build())
                .build();
    }

    // ================= GET ALL ROOMS =================
    public List<RoomDto> getAllRoom() {
        return roomRepository.findAll()
                .stream()
                .map(room -> RoomDto.builder()
                        .id(room.getId())
                        .type(room.getType().toString())
                        .price(room.getPrice())
                        .capacity(room.getCapacity())
                        .imageUrl(room.getImageUrl())
                        .hotelId(room.getHotel().getId())
                        .hotelName(room.getHotel().getName())
                        .build())
                .toList();
    }

    // ================= EDIT ROOM =================
    public RoomDto editRoomDetails(Long id) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Room Not Found"));

        return RoomDto.builder()
                .id(room.getId())
                .type(room.getType().toString())
                .price(room.getPrice())
                .capacity(room.getCapacity())
                .imageUrl(room.getImageUrl())
                .hotelId(room.getHotel().getId())
                .hotelName(room.getHotel().getName())
                .build();
    }

    // ================= UPDATE ROOM =================
    public Boolean updateRoom(RoomDto roomDto, MultipartFile img) throws IOException {

        Room room = roomRepository.findById(roomDto.getId())
                .orElseThrow(() -> new RuntimeException("Room Not Found"));

        // Update fields
        room.setType(RoomType.valueOf(roomDto.getType().toUpperCase()));
        room.setPrice(roomDto.getPrice());
        room.setCapacity(roomDto.getCapacity());

        // Update hotel
        Hotel hotel = hotelRepository.findById(roomDto.getHotelId())
                .orElseThrow(() -> new RuntimeException("Hotel Not Found"));
        room.setHotel(hotel);

        // Update image if provided
        if (img != null && !img.isEmpty()) {

            Files.createDirectories(Paths.get(UPLOAD_DIR));

            String fileName = System.currentTimeMillis() + "_" + img.getOriginalFilename();
            Path filePath = Paths.get(UPLOAD_DIR, fileName);

            Files.copy(img.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            room.setImageUrl(BASE_URL + "/uploads/" + fileName);
        }

        roomRepository.save(room);
        return true;
    }

    // ================= DELETE ROOM =================
    public boolean deleteRoom(Long id) {
        roomRepository.deleteById(id);
        return true;
    }

	public RoomDto getRoomById(Long id) {
		
	 Room room=	roomRepository.findById(id).orElseThrow(()-> new RuntimeException("Room Not Found!"));
	 return RoomDto.builder()
			 .type(room.getType().toString())
			 .capacity(room.getCapacity())
			 .price(room.getPrice())
			 .hotelId(room.getHotel().getId())
			 .build();
	 
	}

	
}