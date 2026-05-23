package com.roomify.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import com.roomify.dto.HotelDto;
import com.roomify.dto.HotelSearchDto;
import com.roomify.dto.RoomSearchDto;
import com.roomify.entity.Hotel;
import com.roomify.entity.Room;
import com.roomify.repository.HotelRepository;
import com.roomify.repository.RoomRepository;
import com.roomify.response.HotelResponse;
import com.roomify.response.HotelSearchResponseDto;
import com.roomify.response.ResponseApi;
import com.roomify.response.ReviewResponse;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class HotelService {
	
	private final HotelRepository hotelRepository;
	private final RoomRepository roomRepository;
	
	String URL="http://localhost:2003/booking/";
	String URL1="http://localhost:2005/review";
	RestTemplate restTemplate=new RestTemplate();

	private final String UPLOAD_DIR = "uploads/";
	
	public ResponseApi<HotelResponse> addHotel(HotelDto hotelDto,MultipartFile img) throws IOException {
					// File Name generate
					String fileName= System.currentTimeMillis()+"_"+ img.getOriginalFilename();
					//File path
					Path filePath=Paths.get(UPLOAD_DIR+fileName);
					//Save file
					Files.copy(img.getInputStream(), filePath);
					
		Hotel hotel= hotelRepository.findByName(hotelDto.getName());
		
		if(hotel==null) {
			hotel=Hotel.builder()
					.name(hotelDto.getName())
					.city(hotelDto.getCity())
					.country(hotelDto.getCountry())
					.address(hotelDto.getAddress())
					.imageUrl("http://localhost:2002/uploads/"+fileName)
					.location(hotelDto.getCity()+","+hotelDto.getCountry())
					.build();
			
			hotel=hotelRepository.save(hotel);
			
			return ResponseApi.<HotelResponse>builder()
			        .success(true)
			        .message("Hotel added successfully")
			        .data(
			            HotelResponse.builder()
			                .id(hotel.getId())
			                .name(hotel.getName())
			                .city(hotel.getCity())
			                .country(hotel.getCountry())
			                .address(hotel.getAddress())
			                .build()
			        )
			        .build();
		}
		return ResponseApi.<HotelResponse>builder().message("Hotel Already Exist!").success(false).build();
	}

	public List<HotelDto> getAllHotel() {
		
		List<Hotel> hotels=hotelRepository.findAll();
		
		return hotels.stream()
	            .map(hotel -> {
	                HotelDto hotelDto = new HotelDto();
	               hotelDto.setId(hotel.getId());
	               hotelDto.setCity(hotel.getCity());
	               hotelDto.setCountry(hotel.getCountry());
	               hotelDto.setName(hotel.getName());
	               hotelDto.setImageUrl(hotel.getImageUrl());
	               hotelDto.setAddress(hotel.getAddress());
	                
	                return hotelDto;
	            })
	            .toList();
	}

	public HotelDto getHotelDetails(Long id) {
		Hotel hotel=hotelRepository.findById(id).orElse(null);
		if(hotel!=null) {
			
			HotelDto hotelDto= HotelDto.builder()
						.id(hotel.getId())
						.name(hotel.getName())
						.country(hotel.getCountry())
						.city(hotel.getCity())
						.address(hotel.getAddress())
						.imageUrl(hotel.getImageUrl())
						.build();
			
			return hotelDto;
		}
		return null;
	}

	public Boolean updateHotel(HotelDto hotelDto, MultipartFile img) throws IOException {
		
		Hotel hotel=hotelRepository.findById(hotelDto.getId()).orElse(null);
		if(hotel!=null) {
			hotel.setName(hotelDto.getName());
			hotel.setCity(hotelDto.getCity());
			hotel.setCountry(hotelDto.getCountry());
			hotel.setAddress(hotelDto.getAddress());
			if (img != null && !img.isEmpty()) {
				// File Name generate
				String fileName= System.currentTimeMillis()+"_"+ img.getOriginalFilename();
				//File path
				Path filePath=Paths.get(UPLOAD_DIR+fileName);
				//Save file
				Files.copy(img.getInputStream(), filePath);
				hotel.setImageUrl("http://localhost:2002/uploads/"+fileName);
			}
			
			
			hotelRepository.save(hotel);
			return true;
		}
		return false;
	}
	@Transactional
	public Boolean deleteHotel(Long id) {
		
		List<Room> rooms= roomRepository.deleteAllByHotelId(id);
		
		hotelRepository.deleteById(id);
		return true;
	}

	public List<HotelSearchResponseDto> searchHotels(HotelSearchDto searchDto, String token) {

	    if (searchDto.getLocation() == null || searchDto.getLocation().trim().isEmpty()) {
	        return Collections.emptyList();
	    }
	
	    String[] keywords = searchDto.getLocation() //"   New   Delhi  "
	            .toLowerCase() //"   new   delhi  "
	            .trim()			// "new   delhi"
	            .split("\\s+"); //["new", "delhi"]
	   
	    Set<Hotel> hotelSet = new HashSet<>(); // its remove duplicates hotel

	    for (String word : keywords) {
	        List<Hotel> hotels = hotelRepository.searchByKeyword(word);
	        hotelSet.addAll(hotels);
	    }

	    List<Hotel> hotels = new ArrayList<>(hotelSet);

	    List<HotelSearchResponseDto> responseList = new ArrayList<>();

	    for (Hotel hotel : hotels) {
	        List<RoomSearchDto> roomList = hotel.getRooms().stream()
	                .filter(room -> {
	                    if (searchDto.getRoomType() != null && !searchDto.getRoomType().isEmpty()) {
	                        return room.getType().toString()
	                                .equalsIgnoreCase(searchDto.getRoomType());
	                    }
	                    return true;
	                })
	                .map(room -> {
	                    boolean available = checkRoomAvailability(
	                            room.getId(),
	                            searchDto.getCheckIn(),
	                            searchDto.getCheckOut(),
	                            token
	                    );
	                    return RoomSearchDto.builder()
	                            .roomId(room.getId())
	                            .roomType(room.getType().toString())
	                            .price(room.getPrice())
	                            .roomImage(room.getImageUrl())
	                            .available(available)
	                            .build();
	                })
	                .toList();
	      
	        if (roomList.isEmpty()) continue;

	        Double avg = getAvgRating(hotel.getId(), token);
	        Long total = getTotalReviews(hotel.getId(), token);

	        responseList.add(HotelSearchResponseDto.builder()
	                .hotelId(hotel.getId())
	                .hotelName(hotel.getName())
	                .location(hotel.getAddress())
	                .hotelImage(hotel.getImageUrl())
	                .rooms(roomList)
	                .avgRating(avg)
	                .totalReviews(total)
	                .build());
	    }
	    return responseList;
	}
	public Double getAvgRating(Long hotelId,String token) {
		String API="/getAvgRating/"+hotelId;
		HttpHeaders headers=new HttpHeaders();
		headers.set("Authorization", "Bearer "+token);
		HttpEntity<?> httpEntity=new HttpEntity<>(headers);
		ResponseEntity<Double>responseEntity=restTemplate.exchange(URL1+API, HttpMethod.GET,httpEntity,Double.class);
		return responseEntity.getBody();
	}
	public Long getTotalReviews(Long hotelId,String token) {
		String API="/getTotalReviews/"+hotelId;
		HttpHeaders headers=new HttpHeaders();
		headers.set("Authorization", "Bearer "+token);
		HttpEntity<?> httpEntity=new HttpEntity<>(headers);
		ResponseEntity<Long> responseEntity=restTemplate.exchange(URL1+API, HttpMethod.GET,httpEntity,Long.class);
		return responseEntity.getBody();
	}
	public boolean checkRoomAvailability(Long roomId, LocalDate checkIn,LocalDate checkOut,String token) {
					String url = URL + "/checkAvailability"  //URL with Query String
					+ "?roomId=" + roomId
					+ "&checkIn=" + checkIn
					+ "&checkOut=" + checkOut;
					HttpHeaders headers = new HttpHeaders();
					headers.set("Authorization", "Bearer " + token);
					HttpEntity<Void> entity = new HttpEntity<>(headers);
					ResponseEntity<Boolean> response = restTemplate.exchange(url,HttpMethod.GET,entity,Boolean.class);
			return response.getBody() != null && response.getBody();
}
	
	public List<ReviewResponse> getAllReview(String token, Long hotelId) {

	    if (token == null) {
	        throw new RuntimeException("Token missing!");
	    }

	    String url = URL1 + "/getAllReview/" + hotelId;

	    HttpHeaders headers = new HttpHeaders();
	    headers.set("Authorization", "Bearer " + token);

	    HttpEntity<Void> entity = new HttpEntity<>(headers);

	    ResponseEntity<List<ReviewResponse>> response =
	            restTemplate.exchange(
	                    url,
	                    HttpMethod.GET,
	                    entity,
	                    new ParameterizedTypeReference<List<ReviewResponse>>() {}
	            );

	    return response.getBody() != null ? response.getBody() : new ArrayList<>();
	}

	public HotelSearchResponseDto getHotel(Long hotelId,LocalDate checkIn, LocalDate checkOut, String token) {

					Hotel hotel = hotelRepository.findById(hotelId).orElseThrow(() -> new RuntimeException("Hotel Not Found!"));
					
					List<ReviewResponse>reviews=getAllReview(token, hotelId);
					
					List<RoomSearchDto> roomList = hotel.getRooms().stream()
					
					.map(room -> {
						boolean available = checkRoomAvailability(
							room.getId(),
							checkIn,
							checkOut,
							token
					);
					return RoomSearchDto.builder()
						.roomId(room.getId())
						.roomType(room.getType().toString())
						.roomImage(room.getImageUrl())
						.price(room.getPrice())
						.available(available)   
						.build();
					})
					.toList();
					
					return HotelSearchResponseDto.builder()
							.hotelId(hotel.getId())
							.hotelName(hotel.getName())
							.hotelImage(hotel.getImageUrl())
							.location(hotel.getAddress())
							.rooms(roomList)
							.reviews(reviews)
							.build();
		}

	public HotelSearchResponseDto viewHotelDetails(Long id, String token) {

    HttpHeaders headers = new HttpHeaders();
    headers.set("Authorization", "Bearer " + token);
    HttpEntity<?> httpEntity = new HttpEntity<>(headers);

    // 🔥 API 1 → Occupied Rooms
    ResponseEntity<Set> occRes = restTemplate.exchange(
            URL + "/occupied-room-ids",
            HttpMethod.GET,
            httpEntity,
            Set.class
    );

    Set<Long> occupiedSet = new HashSet<>();
    if (occRes.getBody() != null) {
        occRes.getBody().forEach(r ->
                occupiedSet.add(Long.valueOf(r.toString()))
        );
    }

    // 🔥 API 2 → Checkout Eligible
    ResponseEntity<Map> checkRes = restTemplate.exchange(
            URL + "/checkout-map",
            HttpMethod.GET,
            httpEntity,
            Map.class
    );

    Map<Long, Long> checkoutMap = new HashMap<>();
    if (checkRes.getBody() != null) {
        checkRes.getBody().forEach((k, v) ->
                checkoutMap.put(
                        Long.valueOf(k.toString()),
                        Long.valueOf(v.toString())
                )
        );
    }

    // 🔥 Hotel fetch
    Hotel hotel = hotelRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Hotel Not Found"));

    List<Room> rooms = roomRepository.findAllByHotelId(hotel.getId());

    List<RoomSearchDto> roomDtos = new ArrayList<>();

    for (Room room : rooms) {

        Long roomId = room.getId();

        boolean isOccupied = occupiedSet.contains(roomId);
        boolean isCheckout = checkoutMap.containsKey(roomId);

        RoomSearchDto dto = RoomSearchDto.builder()
                .roomId(roomId)
                .roomType(room.getType().name())
                .price(room.getPrice())
                .roomImage(room.getImageUrl())

                // 🔥 CORE FIX
                .available(!isOccupied && !isCheckout)
                .showCheckout(isCheckout)
                .bookingId(isCheckout ? checkoutMap.get(roomId) : null)

                .build();

        roomDtos.add(dto);
    }

    // 🔥 Final response
    return HotelSearchResponseDto.builder()
            .hotelId(hotel.getId())
            .hotelName(hotel.getName())
            .hotelImage(hotel.getImageUrl())
            .location(hotel.getCity() + ", " + hotel.getCountry())
            .rooms(roomDtos)
            .avgRating(getAvgRating(id, token))
            .totalReviews(getTotalReviews(id, token))
            .build();
}
	
}
