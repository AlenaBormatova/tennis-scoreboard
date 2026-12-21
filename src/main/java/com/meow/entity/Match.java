package com.meow.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "matches") // "matches" является зарезервированным словом в некоторых СУБД.
    // Здесь проблем не будет, но лучше не выбирать такие названия. (см. файл "sql-keywords.md" в этом же пакете)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Match {

    // Колонки игроков и победителя в `@JoinColumn` названы `player1`, `player2`, `winner`.
        // Для колонок, хранящих внешний ключ, уместно добавлять суффикс `_id`,
        // чтобы было очевидно, что в них хранится идентификатор, а не какая-то другая информация.

    // Связи `@ManyToOne` не имеют явного указания о стратегии загрузки.
        // По умолчанию для `@ManyToOne` используется `FetchType.EAGER`,
        // что приводит к немедленной загрузке связанных сущностей при загрузке `Match`.
        // Это может вызывать проблемы производительности (N+1 запросов) и излишнюю загрузку данных,
        // особенно если связанные объекты не всегда нужны.

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "player1", nullable = false)
    private Player firstPlayer;

    @ManyToOne
    @JoinColumn(name = "player2", nullable = false)
    private Player secondPlayer;

    @ManyToOne
    @JoinColumn(name = "winner", nullable = false)
    private Player winner;

    public Match(Player firstPlayer, Player secondPlayer, Player winner) {
        validateMatch(firstPlayer, secondPlayer, winner);

        this.firstPlayer = firstPlayer;
        this.secondPlayer = secondPlayer;
        this.winner = winner;
    }

    private static void validateMatch(Player firstPlayer, Player secondPlayer, Player winner) {
        if (firstPlayer == null || secondPlayer == null || winner == null) {
            throw new IllegalArgumentException("Players and winner cannot be null");
        }

        if (firstPlayer.getId() == null || secondPlayer.getId() == null || winner.getId() == null) {
            throw new IllegalArgumentException("Players and winner must have an ID");
        }

        if (firstPlayer.getId().equals(secondPlayer.getId())) {
            throw new IllegalArgumentException("Players must be different");
        }

        if (!firstPlayer.getId().equals(winner.getId()) && !secondPlayer.getId().equals(winner.getId())) {
            throw new IllegalArgumentException("Winner must be one of the players");
        }
    }
}