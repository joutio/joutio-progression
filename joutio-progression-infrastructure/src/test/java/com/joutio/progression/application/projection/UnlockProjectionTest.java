package com.joutio.progression.application.projection;

import com.joutio.progression.application.port.out.UnlockRepositoryPort;
import com.joutio.progression.domain.event.TopicProgressEvent;
import com.joutio.progression.domain.identifier.GameIdentifier;
import com.joutio.progression.domain.identifier.PlayerIdentifier;
import com.joutio.progression.domain.identifier.TopicIdentifier;
import com.joutio.progression.domain.model.MasteryTier;
import com.joutio.progression.domain.query.ProgressionQuery;
import com.joutio.progression.domain.query.TitleUnlock;
import org.axonframework.queryhandling.QueryUpdateEmitter;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.function.Predicate;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class UnlockProjectionTest {

    private static final PlayerIdentifier PLAYER = new PlayerIdentifier("u1");
    private static final Instant AT = Instant.parse("2026-12-01T10:00:00Z");
    private static final TopicIdentifier TOPIC = new TopicIdentifier("t1");

    private final UnlockRepositoryPort unlocks = mock(UnlockRepositoryPort.class);
    private final QueryUpdateEmitter emitter = mock(QueryUpdateEmitter.class);
    private final UnlockProjection projection = new UnlockProjection(unlocks, emitter);

    @Test
    void aReachedTier_unlocksItsTitle_atItsDate() {
        projection.on(new TopicProgressEvent.MasteryTierReachedEvent(PLAYER, TOPIC, new GameIdentifier("g1"), MasteryTier.FER, AT));

        TitleUnlock unlock = new TitleUnlock(PLAYER, TOPIC, MasteryTier.FER, AT);
        verify(unlocks).saveTitle(unlock);
        verify(emitter).emit(eq(ProgressionQuery.WatchTitlesQuery.class), any(Predicate.class), eq(unlock));
    }
}
