package com.example.hotelbooking.service;

import com.example.hotelbooking.dto.HotelRequest;
import com.example.hotelbooking.dto.HotelResponse;
import com.example.hotelbooking.dto.RoomRequest;
import com.example.hotelbooking.dto.RoomResponse;
import com.example.hotelbooking.entity.Hotel;
import com.example.hotelbooking.entity.Room;
import com.example.hotelbooking.exception.ResourceNotFoundException;
import com.example.hotelbooking.repository.HotelRepository;
import com.example.hotelbooking.repository.RoomRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class HotelService {

    private final HotelRepository hotelRepository;
    private final RoomRepository roomRepository;

    public HotelService(HotelRepository hotelRepository, RoomRepository roomRepository) {
        this.hotelRepository = hotelRepository;
        this.roomRepository = roomRepository;
    }

    public Page<HotelResponse> searchHotels(String location, Integer starRating, Pageable pageable) {
        return hotelRepository.searchHotels(location, starRating, pageable).map(this::toHotelResponse);
    }

    public HotelResponse getHotelById(Long id) {
        return toHotelResponse(findHotelOrThrow(id));
    }

    public HotelResponse createHotel(HotelRequest request) {
        Hotel hotel = new Hotel(request.getName(), request.getLocation(), request.getDescription(), request.getStarRating());
        return toHotelResponse(hotelRepository.save(hotel));
    }

    public HotelResponse updateHotel(Long id, HotelRequest request) {
        Hotel hotel = findHotelOrThrow(id);
        hotel.setName(request.getName());
        hotel.setLocation(request.getLocation());
        hotel.setDescription(request.getDescription());
        hotel.setStarRating(request.getStarRating());
        return toHotelResponse(hotelRepository.save(hotel));
    }

    public void deleteHotel(Long id) {
        if (!hotelRepository.existsById(id)) throw new ResourceNotFoundException("Hotel", id);
        hotelRepository.deleteById(id);
    }

    public List<RoomResponse> getRoomsByHotelId(Long hotelId) {

        findHotelOrThrow(hotelId);
        return roomRepository.findByHotelId(hotelId).stream().map(this::toRoomResponse).collect(Collectors.toList());
    }

    public RoomResponse addRoomToHotel(RoomRequest request) {
        Hotel hotel = findHotelOrThrow(request.getHotelId());
        Room room = new Room();
        room.setHotel(hotel);
        room.setType(request.getType());
        room.setPrice(request.getPrice());
        return toRoomResponse(roomRepository.save(room));
    }

    public RoomResponse updateRoom(Long roomId, RoomRequest request) {
        Room room = roomRepository.findById(roomId).orElseThrow(() -> new ResourceNotFoundException("Room", roomId));
        room.setType(request.getType());
        room.setPrice(request.getPrice());
        return toRoomResponse(roomRepository.save(room));
    }

    public void deleteRoom(Long roomId) {
        if (!roomRepository.existsById(roomId)) throw new ResourceNotFoundException("Room", roomId);
        roomRepository.deleteById(roomId);
    }

    private Hotel findHotelOrThrow(Long id) {
        return hotelRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Hotel", id));
    }

    private HotelResponse toHotelResponse(Hotel h) {
        return new HotelResponse(h.getId(), h.getName(), h.getLocation(), h.getDescription(), h.getStarRating());
    }

    private RoomResponse toRoomResponse(Room r) {
        return new RoomResponse(r.getId(), r.getType(), r.getPrice());
    }
}
