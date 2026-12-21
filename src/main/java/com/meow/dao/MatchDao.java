package com.meow.dao;

import com.meow.entity.Match;

import java.util.List;

public interface MatchDao {

    void save(Match match);

    List<Match> findAll(int offset, int limit);

    // Точнее findAllByPlayerName
    List<Match> findByPlayerName(String name, int offset, int limit);

    // Точнее countAll
    Long count();

    // Точнее countAllByPlayerName
    Long countByPlayerName(String name);
}