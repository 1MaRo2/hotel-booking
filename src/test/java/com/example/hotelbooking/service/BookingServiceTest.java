package com.example.hotelbooking.service;

import com.example.hotelbooking.dto.BookingRequest;
import com.example.hotelbooking.entity.Booking;
import com.example.hotelbooking.entity.Hotel;
import com.example.hotelbooking.entity.Room;
import com.example.hotelbooking.entity.User;
import com.example.hotelbooking.repository.BookingRepository;
import com.example.hotelbooking.repository.RoomRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock private BookingRepository bookingRepository;
    @Mock private RoomRepository roomRepository;
    @Mock private UserService userService;

    @InjectMocks private BookingService bookingService;

    private Room room;
    private User user;

    @BeforeEach
    void setUp() {
        Hotel hotel = new Hotel("Test Hotel", "Cairo", "A nice hotel", 4);

        room = new Room();
        room.setId(1L);
        room.setHotel(hotel);
        room.setType("Standard");
        room.setPrice(new BigDecimal("100.00"));

        user = new User("testuser", "password", "USER");
    }

    @Test
    void createBooking_Success() {
        BookingRequest request = new BookingRequest(1L,
                LocalDate.now().plusDays(1),
                LocalDate.now().plusDays(4));

        when(roomRepository.findById(1L)).thenReturn(Optional.of(room));
        when(bookingRepository.existsOverlappingBooking(any(), any(), any())).thenReturn(false);
        when(userService.loadUserByUsername("testuser")).thenReturn(user);

        Booking savedBooking = new Booking();
        savedBooking.setId(1L);
        savedBooking.setUser(user);
        savedBooking.setRoom(room);
        savedBooking.setCheckIn(request.checkIn());
        savedBooking.setCheckOut(request.checkOut());
        savedBooking.setStatus("CONFIRMED");
        when(bookingRepository.save(any())).thenReturn(savedBooking);

        var response = bookingService.createBooking(request, "testuser");

        assertNotNull(response);
        assertEquals("CONFIRMED", response.status());
        assertEquals(300.0, response.totalPrice()); // 3 nights * 100
    }

    @Test
    void createBooking_ThrowsWhenRoomAlreadyBooked() {
        BookingRequest request = new BookingRequest(1L,
                LocalDate.now().plusDays(1),
                LocalDate.now().plusDays(3));

        when(roomRepository.findById(1L)).thenReturn(Optional.of(room));
        when(bookingRepository.existsOverlappingBooking(any(), any(), any())).thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> bookingService.createBooking(request, "testuser"));
    }

    @Test
    void createBooking_ThrowsWhenCheckoutBeforeCheckin() {
        BookingRequest request = new BookingRequest(1L,
                LocalDate.now().plusDays(5),
                LocalDate.now().plusDays(2));

        when(roomRepository.findById(1L)).thenReturn(Optional.of(room));

        assertThrows(IllegalArgumentException.class,
                () -> bookingService.createBooking(request, "testuser"));
    }
}
