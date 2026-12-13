package com.meow.dao;

import com.meow.entity.Match;

import java.util.List;

public interface MatchDao {

    Match save(Match match);

    List<Match> findAll(int offset, int limit);

    List<Match> findByPlayerName(String name, int offset, int limit);

    Long count();

    Long countByPlayerName(String name);
}