package com.meow.service;

import com.meow.dao.PlayerDao;
import com.meow.entity.Player;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class PlayerService {

    private final PlayerDao playerDao;

    public PlayerService(PlayerDao playerDao) {
        this.playerDao = playerDao;
    }

    public Player findOrCreatePlayer(String name) {
        Optional<Player> existingPlayer = playerDao.findByName(name);

        if (existingPlayer.isPresent()) {
            return existingPlayer.get();
        }

        Player newPlayer = new Player();
        newPlayer.setName(name);

        playerDao.save(newPlayer);
        return newPlayer;
    }
}