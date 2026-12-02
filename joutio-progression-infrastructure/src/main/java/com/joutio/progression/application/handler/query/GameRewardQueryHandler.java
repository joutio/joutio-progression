package com.joutio.progression.application.handler.query;

import com.joutio.progression.application.service.GameRewardService;
import com.joutio.progression.domain.model.GameRewardResponse;
import com.joutio.progression.domain.query.ProgressionQuery.GetGameRewardQuery;
import org.axonframework.queryhandling.QueryHandler;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Component;

/** Vue vivante de la récompense d'un duel (lecture initiale ; les updates viennent de {@link GameRewardService}). */
@Component
public class GameRewardQueryHandler {

    private final GameRewardService gameRewards;

    public GameRewardQueryHandler(GameRewardService gameRewards) {
        this.gameRewards = gameRewards;
    }

    @QueryHandler
    public @Nullable GameRewardResponse handle(GetGameRewardQuery query) {
        return gameRewards.read(query.gameId(), query.userId()).orElse(null);
    }
}
