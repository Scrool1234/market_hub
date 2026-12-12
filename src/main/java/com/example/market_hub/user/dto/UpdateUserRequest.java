package com.example.market_hub.user.dto;

import jakarta.validation.constraints.NotEmpty;
import org.hibernate.validator.constraints.Length;

public record UpdateUserRequest(
        @NotEmpty @Length(min = 2, max = 50) String firstName,
        @NotEmpty @Length(min = 2, max = 50) String lastName
) {
}
