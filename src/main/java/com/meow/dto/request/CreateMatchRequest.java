package com.meow.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CreateMatchRequest {

    @NotBlank(message = "First player name must not be blank")
    @Size(max = 255, message = "First player name must not exceed 255 characters")
    private String firstPlayerName;

    @NotBlank(message = "Second player name must not be blank")
    @Size(max = 255, message = "Second player name must not exceed 255 characters")
    private String secondPlayerName;
}