package com.joutio.progression.infrastructure.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/** Read model de la progression en duel. */
@Getter
@Setter
@Entity
@Table(name = "duel_progress")
public class DuelProgressJpaEntity {

    @Id
    @Column(name = "user_id", nullable = false)
    private String playerId;

    @Column(name = "rating", nullable = false)
    private int rating;

    @Column(name = "peak_rating", nullable = false)
    private int peakRating;

    @Column(name = "rated_games", nullable = false)
    private int ratedGames;

    @Column(name = "wins", nullable = false)
    private int wins;

    @Column(name = "draws", nullable = false)
    private int draws;

    @Column(name = "losses", nullable = false)
    private int losses;

    @Column(name = "current_win_streak", nullable = false)
    private int currentWinStreak;

    @Column(name = "best_win_streak", nullable = false)
    private int bestWinStreak;

    @Column(name = "best_score", nullable = false)
    private int bestScore;

    @Column(name = "version", nullable = false)
    private long version;
}
