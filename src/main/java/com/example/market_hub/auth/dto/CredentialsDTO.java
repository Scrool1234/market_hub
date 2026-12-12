package com.example.market_hub.auth.dto;


import com.example.market_hub.validation.EmailValid;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CredentialsDTO(

        @EmailValid
        @NotBlank(message = "Email не может быть пустым")
        String email,

        @NotBlank(message = "Пароль не может быть пустым")
        String password

) {
}
