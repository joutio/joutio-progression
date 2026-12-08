package com.joutio.progression.application.handler.event;

import com.joutio.axon.autoconfigure.erasure.AxonEventStoreErasureService;
import com.joutio.identity.domain.event.UserEvent.UserAccountDeletedEvent;
import com.joutio.progression.domain.command.BadgeProgressCommand;
import com.joutio.progression.domain.command.DuelProgressCommand;
import com.joutio.progression.domain.command.GameRewardCommand;
import com.joutio.progression.domain.command.RewardProgressCommand;
import com.joutio.progression.domain.command.TopicProgressCommand;
import org.axonframework.config.ProcessingGroup;
import org.axonframework.eventhandling.EventHandler;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * Suppression du compte : read models du joueur effacés, puis ses agrégats de progression dans l'event store, ses
 * récompenses de partie ({@code game-reward:<userId>:*}) comprises. Les récompenses de partie de ses adversaires
 * restent les leurs.
 */
@Component
@ProcessingGroup("account-deletion-progression")
public class AccountDeletionHandler {

    private static final List<String> USER_TABLES = List.of("topic_progress", "duel_progress", "badge_progress",
            "game_reward", "title_unlock", "badge_unlock", "player_reward", "progression_activity_day_game",
            "progression_activity_day", "progression_activity");

    private final JdbcTemplate jdbcTemplate;
    private final AxonEventStoreErasureService eventStoreErasureService;

    public AccountDeletionHandler(JdbcTemplate jdbcTemplate, AxonEventStoreErasureService eventStoreErasureService) {
        this.jdbcTemplate = jdbcTemplate;
        this.eventStoreErasureService = eventStoreErasureService;
    }

    @EventHandler
    @Transactional
    public void on(UserAccountDeletedEvent event) {
        String userId = event.userId();
        List<String> aggregateIds = new ArrayList<>(List.of(DuelProgressCommand.duelProgressId(userId),
                BadgeProgressCommand.badgeProgressId(userId), RewardProgressCommand.rewardProgressId(userId)));
        jdbcTemplate.queryForList("SELECT topic_id FROM topic_progress WHERE user_id = ?", String.class, userId)
                .forEach(topicId -> aggregateIds.add(TopicProgressCommand.topicProgressId(userId, topicId)));
        jdbcTemplate.queryForList("SELECT game_id FROM game_reward WHERE user_id = ?", String.class, userId)
                .forEach(gameId -> aggregateIds.add(GameRewardCommand.gameRewardId(userId, gameId)));
        USER_TABLES.forEach(table -> jdbcTemplate.update("DELETE FROM " + table + " WHERE user_id = ?", userId));
        eventStoreErasureService.eraseAggregates(aggregateIds);
    }
}
