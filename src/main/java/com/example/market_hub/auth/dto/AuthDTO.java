package com.example.market_hub.auth.dto;


public record AuthDTO(
        String accessToken,
        String refreshToken
) {
}
