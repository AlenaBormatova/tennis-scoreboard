package com.meow.dao.impl;

import com.meow.dao.PlayerDao;
import com.meow.entity.Player;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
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
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery("""
                                    FROM Player
                                    WHERE name = :name""",
                            Player.class)
                    .setParameter("name", name)
                    .uniqueResultOptional();
        }
    }

    @Override
    public Player save(Player player) {
        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();

            try {
                session.persist(player);
                transaction.commit();
            } catch (Exception e) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }

                throw e;
            }

            return player;
        }
    }

    @Override
    public Optional<Player> findById(int id) {
        try (Session session = sessionFactory.openSession()) {
            return Optional.ofNullable(session.find(Player.class, id));
        }
    }
}