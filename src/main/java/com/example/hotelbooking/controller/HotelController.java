package com.example.hotelbooking.controller;

import com.example.hotelbooking.dto.HotelRequest;
import com.example.hotelbooking.dto.HotelResponse;
import com.example.hotelbooking.dto.RoomRequest;
import com.example.hotelbooking.dto.RoomResponse;
import com.example.hotelbooking.service.HotelService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/hotels")
@CrossOrigin(origins = "*", maxAge = 3600)
public class HotelController {

    private final HotelService hotelService;

    public HotelController(HotelService hotelService) {
        this.hotelService = hotelService;
    }

    // ── Public / User endpoints ──────────────────────────────────────────────

    @GetMapping
    public ResponseEntity<Page<HotelResponse>> searchHotels(
            @RequestParam(required = false) String location,
            @RequestParam(required = false) Integer starRating,
            @PageableDefault(size = 10, sort = "name") Pageable pageable) {
        return ResponseEntity.ok(hotelService.searchHotels(location, starRating, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<HotelResponse> getHotelById(@PathVariable Long id) {
        return ResponseEntity.ok(hotelService.getHotelById(id));
    }

    @GetMapping("/{id}/rooms")
    public ResponseEntity<List<RoomResponse>> getRoomsByHotelId(@PathVariable Long id) {
        return ResponseEntity.ok(hotelService.getRoomsByHotelId(id));
    }

    // ── Admin-only endpoints ─────────────────────────────────────────────────

    @PostMapping
    @Secured("ADMIN")
    public ResponseEntity<HotelResponse> createHotel(@Valid @RequestBody HotelRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(hotelService.createHotel(request));
    }

    @PutMapping("/{id}")
    @Secured("ADMIN")
    public ResponseEntity<HotelResponse> updateHotel(@PathVariable Long id,
                                                       @Valid @RequestBody HotelRequest request) {
        return ResponseEntity.ok(hotelService.updateHotel(id, request));
    }

    @DeleteMapping("/{id}")
    @Secured("ADMIN")
    public ResponseEntity<Void> deleteHotel(@PathVariable Long id) {
        hotelService.deleteHotel(id);
        return ResponseEntity.noContent().build();
    }

    // ── Room management (admin only) ─────────────────────────────────────────

    @PostMapping("/rooms")
    @Secured("ADMIN")
    public ResponseEntity<RoomResponse> addRoom(@Valid @RequestBody RoomRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(hotelService.addRoomToHotel(request));
    }

    @PutMapping("/rooms/{roomId}")
    @Secured("ADMIN")
    public ResponseEntity<RoomResponse> updateRoom(@PathVariable Long roomId,
                                                    @Valid @RequestBody RoomRequest request) {
        return ResponseEntity.ok(hotelService.updateRoom(roomId, request));
    }

    @DeleteMapping("/rooms/{roomId}")
    @Secured("ADMIN")
    public ResponseEntity<Void> deleteRoom(@PathVariable Long roomId) {
        hotelService.deleteRoom(roomId);
        return ResponseEntity.noContent().build();
    }
}
