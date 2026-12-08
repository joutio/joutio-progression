package com.joutio.progression.application.projection;

import com.joutio.progression.domain.event.BadgeProgressEvent.BadgeEarnedEvent;
import com.joutio.progression.domain.event.TopicProgressEvent.MasteryTierReachedEvent;
import com.joutio.progression.domain.event.TopicProgressEvent.TopicProgressChangedEvent;
import com.joutio.progression.domain.model.Badge;
import com.joutio.progression.domain.model.BadgeUnlock;
import com.joutio.progression.domain.model.MasteryTier;
import com.joutio.progression.domain.model.TitleUnlock;
import com.joutio.progression.domain.model.TopicProgress;
import com.joutio.progression.domain.port.out.UnlockRepositoryPort;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

class UnlockProjectionTest {

    private static final Instant AT = Instant.parse("2026-12-01T10:00:00Z");

    private final UnlockRepositoryPort unlocks = mock(UnlockRepositoryPort.class);
    private final UnlockProjection projection = new UnlockProjection(unlocks);

    @Test
    void anyHumanGame_unlocksIron_evenAtZeroXp() {
        projection.on(new TopicProgressChangedEvent("u1", "t1", "g1", 0, 0, false, false, new TopicProgress("u1", "t1", 0, 1, 0), AT));

        verify(unlocks).saveTitle(new TitleUnlock("u1", "t1", MasteryTier.FER, AT));
    }

    @Test
    void aTrainingAgainstTheBot_unlocksNothing() {
        projection.on(new TopicProgressChangedEvent("u1", "t1", "g1", 0, 160, true, true, new TopicProgress("u1", "t1", 0, 0, 0), AT));

        verify(unlocks, never()).saveTitle(any());
    }

    @Test
    void tiersAndBadges_areDated() {
        projection.on(new MasteryTierReachedEvent("u1", "t1", MasteryTier.BRONZE, AT, null));
        projection.on(new BadgeEarnedEvent("u1", Badge.FIRST_WIN, AT, "g1", null));

        verify(unlocks).saveTitle(new TitleUnlock("u1", "t1", MasteryTier.BRONZE, AT));
        verify(unlocks).saveBadge(new BadgeUnlock("u1", Badge.FIRST_WIN, AT, "g1"));
    }
}
