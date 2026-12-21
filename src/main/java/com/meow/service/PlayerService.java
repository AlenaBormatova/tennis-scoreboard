package com.meow.service;

import com.meow.dao.PlayerDao;
import com.meow.entity.Player;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PlayerService {

    // При параллельных запросах на создание матча с одним и тем же новым игроком возможен race condition:
        // оба потока получат Optional.empty() из findByName() и попытаются сохранить игрока,
        // из-за чего второй поток упадёт с ошибкой уникальности в БД.
        // Конкретно в этом учебном проекте это можно оставить так и просто иметь в виду,
        // что в таких случаях можно предусмотреть обработку конфликта уникальности
        // (например, через ON CONFLICT в SQL или перехват исключения с повторным поиском).


    private final PlayerDao playerDao;

    // Лучше возвращать из сервиса доменную модель TennisPlayer (а не JPA Entity Player),
        // чтобы изолировать слой работы с БД от остальных сервисов.
    @Transactional
    public Player findOrCreatePlayer(String name) {
        Optional<Player> existingPlayer = playerDao.findByName(name);

        if (existingPlayer.isPresent()) {
            return existingPlayer.get();
        }

        Player newPlayer = new Player(name);

        playerDao.save(newPlayer);
        return newPlayer;
    }
}