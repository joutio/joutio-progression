package com.joutio.progression.application.projection;

import com.joutio.progression.domain.model.Xp;

import com.joutio.progression.domain.event.TopicProgressEvent;
import com.joutio.progression.domain.identifier.GameIdentifier;
import com.joutio.progression.domain.identifier.PlayerIdentifier;
import com.joutio.progression.domain.identifier.TopicIdentifier;
import com.joutio.progression.domain.model.MasteryTier;
import com.joutio.progression.domain.port.out.UnlockRepositoryPort;
import com.joutio.progression.domain.query.TitleUnlock;
import java.time.Instant;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.never;
import static org.mockito.ArgumentMatchers.any;

class UnlockProjectionTest {

    private static final PlayerIdentifier PLAYER = new PlayerIdentifier("u1");
    private static final Instant AT = Instant.parse("2026-12-01T10:00:00Z");
    private static final TopicIdentifier TOPIC = new TopicIdentifier("t1");

    private final UnlockRepositoryPort unlocks = mock(UnlockRepositoryPort.class);
    private final UnlockProjection projection = new UnlockProjection(unlocks);

    @Test
    void anyHumanDuel_unlocksIron_evenAtZeroXp() {
        projection.on(awarded());

        verify(unlocks).saveTitle(new TitleUnlock(PLAYER, TOPIC, MasteryTier.FER, AT));
    }

    private static TopicProgressEvent.TopicXpAwardedEvent awarded() {
        return new TopicProgressEvent.TopicXpAwardedEvent(
                PLAYER, TOPIC, new GameIdentifier("g1"), Xp.none(), Xp.none(), AT);
    }
}
