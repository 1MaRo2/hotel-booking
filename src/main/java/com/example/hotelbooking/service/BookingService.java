package com.example.hotelbooking.service;

import com.example.hotelbooking.dto.BookingRequest;
import com.example.hotelbooking.dto.BookingResponse;
import com.example.hotelbooking.entity.Booking;
import com.example.hotelbooking.entity.Room;
import com.example.hotelbooking.entity.User;
import com.example.hotelbooking.exception.ResourceNotFoundException;
import com.example.hotelbooking.repository.BookingRepository;
import com.example.hotelbooking.repository.RoomRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final RoomRepository roomRepository;
    private final UserService userService;

    public BookingService(BookingRepository bookingRepository,
                          RoomRepository roomRepository,
                          UserService userService) {
        this.bookingRepository = bookingRepository;
        this.roomRepository = roomRepository;
        this.userService = userService;
    }

    public BookingResponse createBooking(BookingRequest request, String username) {
        System.out.println("Creating booking for user: " + username);
        System.out.println("Creating booking for room: " + request.roomId());
        Room room = roomRepository.findById(request.roomId())
                .orElseThrow(() -> new ResourceNotFoundException("Room", request.roomId()));

        // ✅ Validate dates
        if (!request.checkOut().isAfter(request.checkIn())) {
            throw new IllegalArgumentException("Check-out date must be after check-in date");
        }
        if (request.checkIn().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Check-in date cannot be in the past");
        }

        // ✅ Prevent double booking
        if (bookingRepository.existsOverlappingBooking(request.roomId(), request.checkIn(), request.checkOut())) {
            throw new IllegalArgumentException("Room is already booked for the selected dates");
        }

        User user = (User) userService.loadUserByUsername(username);
        System.out.println("Creating booking for user: " + user.getId());

        long days = ChronoUnit.DAYS.between(request.checkIn(), request.checkOut());
        BigDecimal totalPrice = room.getPrice().multiply(BigDecimal.valueOf(days));

        Booking booking = new Booking();
        booking.setUser(user);
        booking.setRoom(room);
        booking.setCheckIn(request.checkIn());
        booking.setCheckOut(request.checkOut());
        booking.setStatus("CONFIRMED");


        return toResponse(bookingRepository.save(booking), totalPrice.doubleValue());
    }

    // ✅ Returns only the current user's bookings
    public List<BookingResponse> getMyBookings(String username) {
        User user = (User) userService.loadUserByUsername(username);
        return bookingRepository.findByUserId(user.getId()).stream()
                .map(b -> {
                    long days = ChronoUnit.DAYS.between(b.getCheckIn(), b.getCheckOut());
                    double price = b.getRoom().getPrice().multiply(BigDecimal.valueOf(days)).doubleValue();
                    return toResponse(b, price);
                })
                .collect(Collectors.toList());
    }

    public BookingResponse cancelBooking(Long id, String username) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking", id));

        // ✅ Users can only cancel their own bookings
        if (!booking.getUser().getUsername().equals(username)) {
            throw new IllegalArgumentException("You can only cancel your own bookings");
        }
        if (booking.getStatus().equals("CANCELLED")) {
            throw new IllegalArgumentException("Booking is already cancelled");
        }
        if (booking.getCheckIn().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Cannot cancel a booking that has already started");
        }

        booking.setStatus("CANCELLED");
        return toResponse(bookingRepository.save(booking), 0.0);
    }

    private BookingResponse toResponse(Booking b, double totalPrice) {
        return new BookingResponse(
                b.getId(),
                b.getStatus(),
                totalPrice,
                b.getRoom().getId(),
                b.getRoom().getType(),
                b.getRoom().getHotel().getName(),
                b.getCheckIn(),
                b.getCheckOut()
        );
    }
}
