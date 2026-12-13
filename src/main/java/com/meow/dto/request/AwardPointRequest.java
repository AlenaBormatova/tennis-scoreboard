package com.meow.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class AwardPointRequest {

    @NotBlank(message = "Player name must not be blank")
    @Size(max = 255, message = "Player name must not exceed 255 characters")
    private String name;
}