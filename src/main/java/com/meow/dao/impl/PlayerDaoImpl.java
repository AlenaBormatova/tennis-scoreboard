package com.meow.dao.impl;

import com.meow.dao.PlayerDao;
import com.meow.entity.Player;
import lombok.RequiredArgsConstructor;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class PlayerDaoImpl implements PlayerDao {

    // Лучше выносить тексты HQL запросов в `private static final` константы.
        // Это улучшает читаемость, позволяет переиспользовать запросы и уберегает от опечаток.

    // Название именованного параметра тоже можно вынести в константу с понятным названием.

    // Можно использовать Spring Data JPA (spring-data-jpa).
        // Это позволит значительно сократить код и использовать удобные интерфейсы Page и Pageable.

    private final SessionFactory sessionFactory;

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
    public void save(Player player) {
        Session session = sessionFactory.getCurrentSession();

        session.persist(player);
    }

    @Override
    public Player getReferenceById(int id) {
        Session session = sessionFactory.getCurrentSession();

        return session.getReference(Player.class, id);
    }
}