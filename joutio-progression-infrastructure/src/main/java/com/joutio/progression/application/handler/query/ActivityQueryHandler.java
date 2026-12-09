package com.joutio.progression.application.handler.query;

import com.joutio.progression.domain.port.in.GetActivityUseCase;
import com.joutio.progression.domain.query.Activity;
import com.joutio.progression.domain.query.ActivityQuery;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

/** Lecture de l'activité journalière sur le bus distribué. */
@Component
public class ActivityQueryHandler {

    private final GetActivityUseCase activity;

    public ActivityQueryHandler(GetActivityUseCase activity) {
        this.activity = activity;
    }

    @QueryHandler
    public Activity handle(ActivityQuery.GetActivityQuery query) {
        return activity.get(query.playerId(), query.from(), query.to());
    }
}
