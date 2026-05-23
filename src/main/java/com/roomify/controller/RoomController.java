package com.roomify.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.roomify.dto.RoomDto;
import com.roomify.response.ResponseApi;
import com.roomify.response.RoomResponse;
import com.roomify.service.RoomService;

import lombok.RequiredArgsConstructor;

import java.io.IOException;
import java.util.List;

import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PutMapping;




@RestController
@RequestMapping("/room")
@RequiredArgsConstructor
public class RoomController {

	private final RoomService roomService;
	
	@PostMapping("/addRoom")
	public ResponseApi<RoomResponse> postMethodName(@ModelAttribute RoomDto roomDto, MultipartFile img) throws IOException {
		
		
		return  roomService.addRoom(roomDto, img);
	}
	
	@GetMapping("/getAllRoom")
	public List<RoomDto> getMethodName() {
		return roomService.getAllRoom();
	}
	@GetMapping("/editRoomDetails/{id}")
	public RoomDto editRoomDetails(@PathVariable Long id) {
		return roomService.editRoomDetails(id);
	}
	@PutMapping("/updateRoom")
	public Boolean updateRoom(@ModelAttribute RoomDto roomDto, MultipartFile img) throws IOException {
		
		
		return roomService.updateRoom(roomDto,img);
	}
	
	@DeleteMapping("/deleteRoom")
	public boolean deleteRoom(@RequestBody Long id) {
		return roomService.deleteRoom(id);
	}
	@GetMapping("/getRoomById/{id}")
	public RoomDto getRoomById(@PathVariable Long id) {
		return roomService.getRoomById(id);
	}
	
	
	
}
