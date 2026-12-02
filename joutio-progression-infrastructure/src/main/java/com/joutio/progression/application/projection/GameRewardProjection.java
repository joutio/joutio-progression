package com.joutio.progression.application.projection;

import com.joutio.progression.application.service.GameRewardService;
import com.joutio.progression.domain.event.BadgeProgressEvent.BadgeEarnedEvent;
import com.joutio.progression.domain.event.DuelProgressEvent.DuelProgressChangedEvent;
import com.joutio.progression.domain.event.TopicProgressEvent.TopicProgressChangedEvent;
import com.joutio.progression.domain.port.out.GameRewardRepositoryPort;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Read model des récompenses de duel ({@code game_reward}) : l'XP de la partie (progression du sujet), l'Elo (duel
 * humain) et les badges qu'elle débloque. Chaque écriture émet la récompense aux joueurs de la partie.
 */
@Component
@ProcessingGroup("game-reward-projection")
public class GameRewardProjection {

    private final GameRewardRepositoryPort gameRewards;
    private final GameRewardService service;

    public GameRewardProjection(GameRewardRepositoryPort gameRewards, GameRewardService service) {
        this.gameRewards = gameRewards;
        this.service = service;
    }

    @EventHandler
    @Transactional
    public void on(TopicProgressChangedEvent event) {
        gameRewards.saveXp(event.gameId(), event.userId(), event.topicId(), event.gameXp(), event.gameScore(),
                event.botGame(), event.progress().xp());
        service.changed(event.gameId());
    }

    @EventHandler
    @Transactional
    public void on(DuelProgressChangedEvent event) {
        gameRewards.saveRating(event.gameId(), event.userId(), event.progress().rating(), event.ratingDelta(),
                event.rated());
        service.changed(event.gameId());
    }

    /** Un badge débloqué par la partie s'ajoute à sa récompense (le read model des déblocages le date). */
    @EventHandler
    @Transactional
    public void on(BadgeEarnedEvent event) {
        if (event.gameId() != null) {
            service.changed(event.gameId());
        }
    }
}
