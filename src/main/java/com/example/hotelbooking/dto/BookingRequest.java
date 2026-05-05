package com.example.hotelbooking.dto;

import java.time.LocalDate;

public record BookingRequest(Long roomId, LocalDate checkIn, LocalDate checkOut) {
}