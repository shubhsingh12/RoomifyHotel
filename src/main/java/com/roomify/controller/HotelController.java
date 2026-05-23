package com.roomify.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.roomify.dto.HotelDto;
import com.roomify.dto.HotelSearchDto;
import com.roomify.response.HotelResponse;
import com.roomify.response.HotelSearchResponseDto;
import com.roomify.response.ResponseApi;
import com.roomify.service.HotelService;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PutMapping;




@RestController
@RequestMapping("/hotel")
@RequiredArgsConstructor
public class HotelController {

	private final HotelService hotelService;
	
	@PostMapping("/addHotel")
	public ResponseApi<HotelResponse> addHotel(@ModelAttribute HotelDto hotelDto, MultipartFile img) throws IOException{
		 
		
		return hotelService.addHotel(hotelDto,img) ;
	}
	
	@GetMapping("/getAllHotel")
	public List<HotelDto> getAllHotel() {
		return hotelService.getAllHotel();
	}
	
	@GetMapping("/getHotelDetails/{id}")
	public HotelDto getMethodName(@PathVariable Long id) {
		return hotelService.getHotelDetails(id);
	}
	
	@PutMapping("/update")
	public Boolean updateHotel(@ModelAttribute HotelDto hotelDto, MultipartFile img) throws IOException {
		
		return hotelService.updateHotel(hotelDto, img);
	}
	
	@DeleteMapping("/deleteHotel")
	public Boolean deleteHotel(@RequestBody Long id) {
		return hotelService.deleteHotel(id);
	}
	@PostMapping("/searchHotels")
	public List<HotelSearchResponseDto> searchHotel(@RequestBody HotelSearchDto searchDto,HttpServletRequest request) {
		String authHeader = request.getHeader("Authorization");
	    if (authHeader == null || !authHeader.startsWith("Bearer ")) {
	        throw new RuntimeException("Invalid token");
	    }

	    String token = authHeader.substring(7);
		return hotelService.searchHotels(searchDto,token);
	}
	
	@GetMapping("/getHotel/{hotelId}/{checkIn}/{checkOut}")
	public HotelSearchResponseDto getHotel(@PathVariable Long hotelId,@PathVariable LocalDate checkIn,@PathVariable LocalDate checkOut,HttpServletRequest request) {
		String authHeader = request.getHeader("Authorization");
	    if (authHeader == null || !authHeader.startsWith("Bearer ")) {
	        throw new RuntimeException("Invalid token");
	    }

	    String token = authHeader.substring(7);
		
		return hotelService.getHotel(hotelId,checkIn,checkOut,token);
	}
	
	@GetMapping("/viewHotelDetails/{id}")
	public HotelSearchResponseDto viewHotelDetails(@PathVariable Long id,HttpServletRequest request) {
		String authHeader = request.getHeader("Authorization");
	    if (authHeader == null || !authHeader.startsWith("Bearer ")) {
	        throw new RuntimeException("Invalid token");
	    }

	    String token = authHeader.substring(7);
		return hotelService.viewHotelDetails(id,token) ;
	}
	
	
	
}
