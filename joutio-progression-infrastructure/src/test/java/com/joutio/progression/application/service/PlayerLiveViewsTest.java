package com.joutio.progression.application.service;

import com.joutio.progression.domain.model.Badge;
import com.joutio.progression.domain.model.BadgeProgress;
import com.joutio.progression.domain.model.DuelProgress;
import com.joutio.progression.domain.model.ProgressionResponse;
import com.joutio.progression.domain.port.out.BadgeProgressRepositoryPort;
import com.joutio.progression.domain.port.out.DuelProgressRepositoryPort;
import com.joutio.progression.domain.port.out.LiveVersionPort;
import com.joutio.progression.domain.port.out.PlayerRewardRepositoryPort;
import org.axonframework.queryhandling.QueryUpdateEmitter;
import com.joutio.progression.domain.query.ProgressionQuery;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PlayerLiveViewsTest {

    private final DuelProgressRepositoryPort duels = mock(DuelProgressRepositoryPort.class);
    private final BadgeProgressRepositoryPort badges = mock(BadgeProgressRepositoryPort.class);
    private final LiveVersionPort versions = mock(LiveVersionPort.class);
    private final QueryUpdateEmitter emitter = mock(QueryUpdateEmitter.class);
    private final PlayerLiveViews views = new PlayerLiveViews(duels, badges, mock(PlayerRewardRepositoryPort.class),
            versions, emitter);

    @Test
    void aPlayerWithoutDuel_hasTheInitialProgression() {
        when(duels.findAll(List.of("u1"))).thenReturn(Map.of());
        when(badges.findAll(List.of("u1"))).thenReturn(Map.of());

        ProgressionResponse progression = views.progression("u1");

        assertThat(progression.rating()).isEqualTo(200);
        assertThat(progression.badges()).isEmpty();
        assertThat(progression.gamesPlayed()).isZero();
    }

    @Test
    @SuppressWarnings("unchecked")
    void change_composesDuelAndBadges_atTheNewVersion() {
        when(versions.increment("progression", "u1")).thenReturn(7L);
        when(versions.current("progression", "u1")).thenReturn(7L);
        when(duels.findAll(List.of("u1"))).thenReturn(Map.of("u1", new DuelProgress(230, 240, 3, 2, 0, 1, 0, 2, 150)));
        when(badges.findAll(List.of("u1"))).thenReturn(Map.of("u1",
                BadgeProgress.initial().withBadges(java.util.Set.of(Badge.FIRST_WIN))));

        views.progressionChanged("u1");

        ArgumentCaptor<ProgressionResponse> resource = ArgumentCaptor.forClass(ProgressionResponse.class);
        verify(emitter).emit(eq(ProgressionQuery.GetPlayerProgressionQuery.class), any(Predicate.class),
                resource.capture());
        assertThat(resource.getValue().version()).isEqualTo(7);
        assertThat(resource.getValue().rating()).isEqualTo(230);
        assertThat(resource.getValue().gamesPlayed()).isEqualTo(3);
        assertThat(resource.getValue().badges()).extracting(ProgressionResponse.BadgeResponse::code)
                .containsExactly("FIRST_WIN");
    }
}
