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

    private final PlayerDao playerDao;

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