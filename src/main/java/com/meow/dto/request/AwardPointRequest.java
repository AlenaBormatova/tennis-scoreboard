package com.meow.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class AwardPointRequest {

    @NotBlank(message = "Player name must not be blank")
    private String name;
}