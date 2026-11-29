package com.meow.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CreateMatchRequest {

    @NotBlank(message = "First player name must not be blank")
    private String firstPlayerName;

    @NotBlank(message = "Second player name must not be blank")
    private String secondPlayerName;

}