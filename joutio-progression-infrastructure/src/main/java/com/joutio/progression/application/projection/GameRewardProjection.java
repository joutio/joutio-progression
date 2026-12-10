package com.joutio.progression.application.projection;

import com.joutio.progression.domain.event.BadgeProgressEvent;
import com.joutio.progression.domain.event.DuelProgressEvent;
import com.joutio.progression.domain.event.TopicProgressEvent;
import com.joutio.progression.domain.identifier.GameIdentifier;
import com.joutio.progression.domain.identifier.PlayerIdentifier;
import com.joutio.progression.domain.port.out.GameRewardRepositoryPort;
import com.joutio.progression.domain.query.GameReward;
import com.joutio.progression.domain.query.ProgressionQuery;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.ResetHandler;
import org.axonframework.queryhandling.QueryUpdateEmitter;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.util.function.UnaryOperator;

/**
 * La récompense d'une partie, par joueur : assemblée depuis l'XP du sujet, le duel compté et les badges débloqués par la
 * partie, dans l'ordre où ces faits arrivent ; chacun porte ses valeurs. La version est celle de la ligne.
 */
@Component
@ProcessingGroup("game-reward-projection")
public class GameRewardProjection {

    private final GameRewardRepositoryPort gameRewards;
    private final QueryUpdateEmitter emitter;

    public GameRewardProjection(GameRewardRepositoryPort gameRewards, QueryUpdateEmitter emitter) {
        this.gameRewards = gameRewards;
        this.emitter = emitter;
    }

    @EventHandler
    @Transactional
    public void on(TopicProgressEvent.TopicXpAwardedEvent event) {
        update(event.playerId(), event.gameId(), reward -> reward.with(event));
    }

    @EventHandler
    @Transactional
    public void on(DuelProgressEvent.DuelRecordedEvent event) {
        update(event.playerId(), event.gameId(), reward -> reward.with(event));
    }

    @EventHandler
    @Transactional
    public void on(BadgeProgressEvent.BadgeEarnedEvent event) {
        if (event.gameId() != null) {
            update(event.playerId(), event.gameId(), reward -> reward.with(event));
        }
    }

    @ResetHandler
    @Transactional
    public void reset() {
        gameRewards.deleteAll();
    }

    private void update(PlayerIdentifier playerId,
                        GameIdentifier gameId,
                        UnaryOperator<GameReward> change) {
        GameReward current = gameRewards.find(playerId, gameId)
                .orElseGet(() -> GameReward.empty(playerId, gameId));
        GameReward updated = change.apply(current);
        gameRewards.save(updated);
        emitter.emit(ProgressionQuery.GetGameRewardQuery.class,
                query -> query.playerId().equals(playerId) && query.gameId().equals(gameId),
                updated);
    }
}
