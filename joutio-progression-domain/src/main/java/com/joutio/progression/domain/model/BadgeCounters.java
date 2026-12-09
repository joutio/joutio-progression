package com.joutio.progression.domain.model;

import com.joutio.progression.domain.identifier.TopicIdentifier;
import org.jmolecules.ddd.types.ValueObject;
import java.time.LocalDate;

/**
 * Les compteurs sur lesquels se mesurent les badges : les duels entre humains et les faits hors duel (abonnés gagnés,
 * défis aboutis). Chaque {@link BadgeMetric} y lit sa valeur ({@link #value(BadgeMetric)}).
 */
public record BadgeCounters(
        int humanDuels,
        int humanWins,
        WinStreak winStreak,
        int perfectDuels,
        AnswerCount fastAnswers,
        AnswerCount imageCorrectAnswers,
        TopicXpTally topicXp,
        DayStreak dayStreak,
        int followersGained,
        int challengesSent
) implements ValueObject {

    public static BadgeCounters none() {
        return new BadgeCounters(
                0,
                0,
                WinStreak.none(),
                0,
                AnswerCount.none(),
                AnswerCount.none(),
                TopicXpTally.none(),
                DayStreak.none(),
                0,
                0);
    }

    /** Les compteurs après un duel entre humains, joué le jour local {@code day}. */
    public BadgeCounters afterDuel(TopicIdentifier topicId, DuelPerformance performance, LocalDate day) {
        int wins = humanWins;
        if (performance.outcome().won()) {
            wins = humanWins + 1;
        }
        int perfects = perfectDuels;
        if (performance.score().perfect()) {
            perfects = perfectDuels + 1;
        }
        return new BadgeCounters(
                humanDuels + 1,
                wins,
                winStreak.after(performance.outcome()),
                perfects,
                fastAnswers.plus(performance.fastAnswers()),
                imageCorrectAnswers.plus(performance.imageCorrectAnswers()),
                topicXp.with(topicId, performance.xp()),
                dayStreak.after(day),
                followersGained,
                challengesSent);
    }

    public BadgeCounters afterFollower() {
        return new BadgeCounters(
                humanDuels,
                humanWins,
                winStreak,
                perfectDuels,
                fastAnswers,
                imageCorrectAnswers,
                topicXp,
                dayStreak,
                followersGained + 1,
                challengesSent);
    }

    public BadgeCounters afterChallenge() {
        return new BadgeCounters(
                humanDuels,
                humanWins,
                winStreak,
                perfectDuels,
                fastAnswers,
                imageCorrectAnswers,
                topicXp,
                dayStreak,
                followersGained,
                challengesSent + 1);
    }

    /**
     * La valeur d'une métrique : record atteint pour les séries (victoires, jours joués), sujet le mieux joué pour la
     * maîtrise. {@code EARNED_BADGES} se mesure sur les badges acquis et {@code ONE_SHOT} n'a pas de valeur : zéro.
     */
    public int value(BadgeMetric metric) {
        return switch (metric) {
            case HUMAN_DUELS -> humanDuels;
            case HUMAN_WINS -> humanWins;
            case TOPIC_MASTERY -> topicXp.highest().value();
            case DISTINCT_TOPICS -> topicXp.playedTopics();
            case WIN_STREAK -> winStreak.best();
            case PERFECT_DUELS -> perfectDuels;
            case FAST_ANSWERS -> fastAnswers.value();
            case DAILY_STREAK -> dayStreak.longestStreak();
            case FOLLOWERS_GAINED -> followersGained;
            case CHALLENGES_SENT -> challengesSent;
            case IMAGE_CORRECT -> imageCorrectAnswers.value();
            case EARNED_BADGES, ONE_SHOT -> 0;
        };
    }
}
