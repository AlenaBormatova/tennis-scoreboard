package com.meow.dao.impl;

import com.meow.dao.MatchDao;
import com.meow.entity.Match;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class MatchDaoImpl implements MatchDao {

    private final SessionFactory sessionFactory;

    public MatchDaoImpl(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    @Override
    public Match save(Match match) {
        Session session = sessionFactory.getCurrentSession();

        session.persist(match);

        return match;
    }

    @Override
    public List<Match> findAll(int page, int pageSize) {
        Session session = sessionFactory.getCurrentSession();

        return session.createQuery("""
                                SELECT m
                                FROM Match m
                                JOIN FETCH m.firstPlayer
                                JOIN FETCH m.secondPlayer
                                JOIN FETCH m.winner
                                ORDER BY m.id""",
                        Match.class)
                .setFirstResult(page * pageSize)
                .setMaxResults(pageSize)
                .getResultList();
    }

    @Override
    public List<Match> findByPlayerName(String name, int page, int pageSize) {
        Session session = sessionFactory.getCurrentSession();

        return session.createQuery(
                        """
                                FROM Match m
                                JOIN FETCH m.firstPlayer
                                JOIN FETCH m.secondPlayer
                                JOIN FETCH m.winner
                                WHERE LOWER(m.firstPlayer.name) LIKE LOWER(:name)
                                OR LOWER(m.secondPlayer.name) LIKE LOWER(:name)
                                ORDER BY m.id""",
                        Match.class)
                .setParameter("name", "%" + name + "%")
                .setFirstResult(page * pageSize)
                .setMaxResults(pageSize)
                .getResultList();
    }

    @Override
    public Long count() {
        Session session = sessionFactory.getCurrentSession();

        return session.createQuery("SELECT COUNT(m) FROM Match m", Long.class)
                .getSingleResult();
    }

    @Override
    public Long countByPlayerName(String name) {
        Session session = sessionFactory.getCurrentSession();

        return session.createQuery("""
                                SELECT COUNT(m)
                                FROM Match m
                                WHERE LOWER(m.firstPlayer.name) LIKE LOWER(:name)
                                OR LOWER(m.secondPlayer.name) LIKE LOWER(:name)""",
                        Long.class)
                .setParameter("name", "%" + name + "%")
                .getSingleResult();
    }
}