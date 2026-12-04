package com.meow.controller;

import com.meow.dto.request.AwardPointRequest;
import com.meow.dto.request.CreateMatchRequest;
import com.meow.dto.response.CreateMatchResponse;
import com.meow.dto.response.MatchScoreResponse;
import com.meow.entity.Player;
import com.meow.service.OngoingMatchesService;
import com.meow.service.PlayerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@RestController
@RequestMapping("/matches")
public class MatchController {

    private final OngoingMatchesService ongoingMatchesService;
    private final PlayerService playerService;

    public MatchController(OngoingMatchesService ongoingMatchesService, PlayerService playerService) {
        this.ongoingMatchesService = ongoingMatchesService;
        this.playerService = playerService;
    }

    @PostMapping
    public ResponseEntity<CreateMatchResponse> createMatch(@Valid @RequestBody CreateMatchRequest request) {
        String firstPlayerName = request.getFirstPlayerName();
        String secondPlayerName = request.getSecondPlayerName();

        firstPlayerName = firstPlayerName.strip();
        secondPlayerName = secondPlayerName.strip();

        validateDifferentPlayers(firstPlayerName, secondPlayerName);

        Player firstPlayer = playerService.findOrCreatePlayer(firstPlayerName);
        Player secondPlayer = playerService.findOrCreatePlayer(secondPlayerName);

        UUID uuid = ongoingMatchesService.createMatch(firstPlayer, secondPlayer);

        CreateMatchResponse response = new CreateMatchResponse(uuid);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{uuid}")
    public MatchScoreResponse getMatchScore(@PathVariable("uuid") UUID uuid) {
        return ongoingMatchesService.getMatchScore(uuid);
    }

    @PostMapping("/{uuid}/point")
    public MatchScoreResponse awardPoint(@PathVariable("uuid") UUID uuid, @Valid @RequestBody AwardPointRequest request) {
        return ongoingMatchesService.awardPoint(uuid, request.getName());
    }

    private void validateDifferentPlayers(String firstPlayerName, String secondPlayerName) {
        if (firstPlayerName.equals(secondPlayerName)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Player names must be different");
        }
    }
}