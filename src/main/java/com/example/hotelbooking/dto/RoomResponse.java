package com.example.hotelbooking.dto;

import java.math.BigDecimal;

public record RoomResponse(Long id, String type, BigDecimal price) {
}