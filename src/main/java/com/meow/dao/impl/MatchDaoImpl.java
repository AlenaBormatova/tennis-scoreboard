package com.meow.dao.impl;

import com.meow.dao.MatchDao;
import com.meow.entity.Match;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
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
        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();

            try {
                session.persist(match);
                transaction.commit();
            } catch (Exception e) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }

                throw e;
            }

            return match;
        }
    }

    @Override
    public List<Match> findAll(int page, int pageSize) {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery("""
                                    SELECT m
                                    FROM Match m
                                    ORDER BY m.id""",
                            Match.class)
                    .setFirstResult(page * pageSize)
                    .setMaxResults(pageSize)
                    .getResultList();
        }
    }

    @Override
    public List<Match> findByPlayerName(String name, int page, int pageSize) {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery(
                            """
                                    FROM Match m
                                    WHERE LOWER(m.firstPlayer.name) LIKE LOWER(:name)
                                    OR LOWER(m.secondPlayer.name) LIKE LOWER(:name)
                                    ORDER BY m.id""",
                            Match.class)
                    .setParameter("name", "%" + name + "%")
                    .setFirstResult(page * pageSize)
                    .setMaxResults(pageSize)
                    .getResultList();
        }
    }

    @Override
    public Long count() {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery("SELECT COUNT(m) FROM Match m", Long.class)
                    .getSingleResult();
        }
    }

    @Override
    public Long countByPlayerName(String name) {
        try (Session session = sessionFactory.openSession()) {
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
}