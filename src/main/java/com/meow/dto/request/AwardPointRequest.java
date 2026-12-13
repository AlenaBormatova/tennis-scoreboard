package com.meow.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AwardPointRequest(
        @NotBlank(message = "Player name must not be blank")
        @Size(max = 255, message = "Player name must not exceed 255 characters")
        String name
) {
}