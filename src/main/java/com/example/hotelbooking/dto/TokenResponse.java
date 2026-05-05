// src/main/java/com/example/hotelbooking/dto/TokenResponse.java
package com.example.hotelbooking.dto;

public class TokenResponse {

    private String token;
    private String type = "Bearer";

    public TokenResponse(String accessToken) {
        this.token = accessToken;
    }

    // Getters and Setters
    public String getAccessToken() {
        return token;
    }

    public void setAccessToken(String accessToken) {
        this.token = accessToken;
    }

    public String getTokenType() {
        return type;
    }

    public void setTokenType(String tokenType) {
        this.type = tokenType;
    }
}