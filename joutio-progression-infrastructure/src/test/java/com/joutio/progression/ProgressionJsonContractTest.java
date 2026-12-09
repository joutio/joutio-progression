package com.joutio.progression;

import com.joutio.progression.domain.model.AnswerCount;
import com.joutio.progression.domain.model.DuelOutcome;
import com.joutio.progression.domain.model.DuelPerformance;
import com.joutio.progression.domain.model.EarnedBadges;
import com.joutio.progression.domain.model.GameScore;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.joutio.microservice.autoconfigure.jackson.JoutioJMoleculesModule;
import com.joutio.progression.domain.identifier.PlayerIdentifier;
import com.joutio.progression.domain.identifier.TopicIdentifier;
import com.joutio.progression.domain.model.Badge;
import com.joutio.progression.domain.model.BadgeCounters;
import com.joutio.progression.domain.query.BadgeProgress;
import com.joutio.progression.domain.query.ProgressionQuery;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Les value objects voyagent comme leur valeur (bus, REST), dans les deux sens. */
class ProgressionJsonContractTest {

    private final ObjectMapper mapper = new ObjectMapper()
            .registerModule(new JoutioJMoleculesModule())
            .registerModule(new JavaTimeModule());

    @Test
    void badgeProgress_writesTheTopicXpByTopic() throws Exception {
        TopicIdentifier topic = new TopicIdentifier("t1");
        BadgeCounters counters = BadgeCounters.none()
                .afterDuel(topic, new DuelPerformance(new GameScore(100), DuelOutcome.WIN, new AnswerCount(3), new AnswerCount(1)), LocalDate.of(2026, 12, 1));
        EarnedBadges badges = EarnedBadges.none().with(Badge.FIRST_WIN);
        BadgeProgress progress = new BadgeProgress(new PlayerIdentifier("u1"), counters, badges, 1);

        JsonNode json = mapper.valueToTree(progress);

        assertEquals("u1", json.get("playerId").asText());
        assertEquals(150, json.get("counters").get("topicXp").get("t1").asInt());
        assertEquals(3, json.get("counters").get("fastAnswers").asInt());
        assertEquals("FIRST_WIN", json.get("badges").get(0).asText());
        assertEquals(progress, mapper.treeToValue(json, BadgeProgress.class));
    }

    @Test
    void queries_roundTripTheirIdentifiers() throws Exception {
        ProgressionQuery.GetTopicProgressQuery query = new ProgressionQuery.GetTopicProgressQuery(
                new PlayerIdentifier("u1"), new TopicIdentifier("t1"));

        JsonNode json = mapper.valueToTree(query);

        assertEquals("t1", json.get("topicId").asText());
        assertEquals(query, mapper.treeToValue(json, ProgressionQuery.GetTopicProgressQuery.class));
    }
}
