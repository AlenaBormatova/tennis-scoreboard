package com.meow.dao.impl;

import com.meow.dao.PlayerDao;
import com.meow.entity.Player;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class PlayerDaoImpl implements PlayerDao {

    private final SessionFactory sessionFactory;

    public PlayerDaoImpl(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    @Override
    public Optional<Player> findByName(String name) {
        Session session = sessionFactory.getCurrentSession();

        return session.createQuery("""
                                FROM Player
                                WHERE name = :name""",
                        Player.class)
                .setParameter("name", name)
                .uniqueResultOptional();
    }

    @Override
    public Player save(Player player) {
        Session session = sessionFactory.getCurrentSession();

        session.persist(player);

        return player;
    }

    @Override
    public Optional<Player> findById(int id) {
        Session session = sessionFactory.getCurrentSession();

        return Optional.ofNullable(session.find(Player.class, id));
    }
}