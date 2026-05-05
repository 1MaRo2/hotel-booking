package com.example.hotelbooking.dto;

import java.time.LocalDate;

public record BookingResponse(
        Long id,
        String status,
        double totalPrice,
        Long roomId,
        String roomType,
        String hotelName,
        LocalDate checkIn,
        LocalDate checkOut
) {}
