package com.joutio.progression.application.handler.query;

import com.joutio.progression.application.port.in.GetActivityUseCase;
import com.joutio.progression.domain.query.Activity;
import com.joutio.progression.domain.query.ActivityDay;
import com.joutio.progression.domain.query.ActivityQuery;
import org.axonframework.queryhandling.QueryHandler;
import org.jspecify.annotations.Nullable;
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

    /** Veille : aucune valeur initiale, seuls les jours joués suivants sont poussés. */
    @QueryHandler
    public @Nullable ActivityDay handle(ActivityQuery.WatchActivityQuery query) {
        return null;
    }
}
