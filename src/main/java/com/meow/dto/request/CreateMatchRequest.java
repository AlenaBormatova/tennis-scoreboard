package com.meow.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateMatchRequest(

        // В аннотации @Size можно использовать плейсхолдеры в фигурных скобках:
            // "First player name must not exceed {max} characters",
            // тогда соответствующие значения подставятся автоматически.

        @NotBlank(message = "First player name must not be blank")
        @Size(max = 255, message = "First player name must not exceed 255 characters")
        String firstPlayerName,

        @NotBlank(message = "Second player name must not be blank")
        @Size(max = 255, message = "Second player name must not exceed 255 characters")
        String secondPlayerName
) {
}