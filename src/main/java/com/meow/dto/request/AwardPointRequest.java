package com.meow.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AwardPointRequest(

        // В аннотации @Size можно использовать плейсхолдеры в фигурных скобках:
            // "Player name must not exceed {max} characters",
            // тогда соответствующие значения подставятся автоматически.

        @NotBlank(message = "Player name must not be blank")
        @Size(max = 255, message = "Player name must not exceed 255 characters")
        String name
) {
}