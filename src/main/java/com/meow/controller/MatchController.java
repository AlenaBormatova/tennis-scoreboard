package com.meow.controller;

import com.meow.dto.request.AwardPointRequest;
import com.meow.dto.request.CreateMatchRequest;
import com.meow.dto.response.CreateMatchResponse;
import com.meow.dto.response.FinishedMatchesResponse;
import com.meow.dto.response.MatchScoreResponse;
import com.meow.service.FinishedMatchesService;
import com.meow.service.OngoingMatchesService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/matches")
@RequiredArgsConstructor
public class MatchController {

    private final OngoingMatchesService ongoingMatchesService;
    private final FinishedMatchesService finishedMatchesService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CreateMatchResponse createMatch(@Valid @RequestBody CreateMatchRequest request) {
        String firstPlayerName = request.firstPlayerName();
        String secondPlayerName = request.secondPlayerName();

        // Для других эндпоинтов DTO создаётся в сервисе, а для этого в контроллере.
            // Для единообразия лучше и CreateMatchResponse возвращать из сервиса
            // или наоборот собирать все DTO в контроллере.
        UUID uuid = ongoingMatchesService.createMatch(firstPlayerName, secondPlayerName);

        return new CreateMatchResponse(uuid);
    }

    @GetMapping("/{uuid}")
    public MatchScoreResponse getMatchScore(@PathVariable("uuid") UUID uuid) {
        return ongoingMatchesService.getMatchScore(uuid);
    }

    @PostMapping("/{uuid}/point")
    public MatchScoreResponse awardPoint(@PathVariable("uuid") UUID uuid, @Valid @RequestBody AwardPointRequest request) {
        return ongoingMatchesService.awardPoint(uuid, request.name());
    }

    // Можно добавить валидацию параметра page (например, @PositiveOrZero или @Min(0)),
        // чтобы при передаче отрицательного номера страницы клиент сразу получал 400 Bad Request.
    @GetMapping
    public FinishedMatchesResponse getFinishedMatches(@RequestParam(defaultValue = "0", name = "page") int page,
                                                      @RequestParam(required = false, name = "player_name") String playerName) {
        return finishedMatchesService.findMatches(page, playerName);
    }
}