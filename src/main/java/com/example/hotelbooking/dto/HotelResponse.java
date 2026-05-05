package com.example.hotelbooking.dto;

public record HotelResponse(Long id, String name, String location, String description, Integer starRating) {
}