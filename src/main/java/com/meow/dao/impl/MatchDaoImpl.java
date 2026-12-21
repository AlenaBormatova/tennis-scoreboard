package com.meow.dao.impl;

import com.meow.dao.MatchDao;
import com.meow.entity.Match;
import lombok.RequiredArgsConstructor;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class MatchDaoImpl implements MatchDao {

    // Лучше выносить тексты HQL запросов в `private static final` константы.
        // Это улучшает читаемость, позволяет переиспользовать запросы и уберегает от опечаток.

    // Название именованного параметра тоже можно вынести в константу с понятным названием.

    // В HQL запросах используется ORDER BY без явного указания порядка.
        // По умолчанию это сортировка по возрастанию (ASC).
        // При таком подходе последний сыгранный матч окажется последним в списке и
        // пользователю придётся листать до последней страницы, чтобы найти его в списке завершённых матчей.
        // Лучше использовать сортировку по убыванию и явно указать `ORDER BY m.id DESC`.
        // Это улучшит пользовательский опыт.

    // В findAll запрос начинается с SELECT m FROM Match m..., а в findByPlayerName — сразу с FROM Match m....
        // Для единообразия лучше писать в одном стиле (например, везде указывать SELECT m).

    // Можно использовать Spring Data JPA (spring-data-jpa).
        // Это позволит значительно сократить код и использовать удобные интерфейсы Page и Pageable.

    private final SessionFactory sessionFactory;

    @Override
    public void save(Match match) {
        Session session = sessionFactory.getCurrentSession();

        session.persist(match);
    }

    @Override
    public List<Match> findAll(int offset, int limit) {
        Session session = sessionFactory.getCurrentSession();

        return session.createQuery("""
                                SELECT m
                                FROM Match m
                                JOIN FETCH m.firstPlayer
                                JOIN FETCH m.secondPlayer
                                JOIN FETCH m.winner
                                ORDER BY m.id""",
                        Match.class)
                .setFirstResult(offset)
                .setMaxResults(limit)
                .getResultList();
    }

    @Override
    public List<Match> findByPlayerName(String name, int offset, int limit) {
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

                // При поиске через LIKE спецсимволы '%' и '_' в имени игрока сработают как SQL-шаблоны
                    // (что создаёт вектор для Wildcard-инъекции и может привести к лишней нагрузке на БД),
                    // их стоит экранировать.
                .setParameter("name", "%" + name + "%")
                .setFirstResult(offset)
                .setMaxResults(limit)
                .getResultList();
    }

    // Функция COUNT() в SQL никогда не возвращает NULL, поэтому из метода лучше возвращать примитивный тип long вместо обёртки.
    @Override
    public Long count() {
        Session session = sessionFactory.getCurrentSession();

        // Текст HQL запроса удобнее читать, когда он логично разбит на строки, даже если он короткий.
            // Для визуального разделения запросов на строки лучше использовать текстовые блоки.
        return session.createQuery("SELECT COUNT(m) FROM Match m", Long.class)
                .getSingleResult();
    }

    // Функция COUNT() в SQL никогда не возвращает NULL, поэтому из метода лучше возвращать примитивный тип long вместо обёртки.
    @Override
    public Long countByPlayerName(String name) {
        Session session = sessionFactory.getCurrentSession();

        return session.createQuery("""
                                SELECT COUNT(m)
                                FROM Match m
                                WHERE LOWER(m.firstPlayer.name) LIKE LOWER(:name)
                                OR LOWER(m.secondPlayer.name) LIKE LOWER(:name)""",
                        Long.class)

                // При поиске через LIKE спецсимволы '%' и '_' в имени игрока сработают как SQL-шаблоны
                    // (что создаёт вектор для Wildcard-инъекции и может привести к лишней нагрузке на БД),
                    // их стоит экранировать.
                .setParameter("name", "%" + name + "%")
                .getSingleResult();
    }
}