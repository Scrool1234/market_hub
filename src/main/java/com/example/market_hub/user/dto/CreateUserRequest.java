package com.example.market_hub.user.dto;

import com.example.market_hub.validation.EmailValid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateUserRequest(
        @NotBlank(message = "Имя не должно быть пустым") String firstName,
        @NotBlank(message = "Фамилия не должна быть пустым") String lastName,
        @EmailValid @NotBlank(message = "Email не должен быть пустым") String email,
        @Size(min = 6, max = 13) String password,
        String phone) {

}
