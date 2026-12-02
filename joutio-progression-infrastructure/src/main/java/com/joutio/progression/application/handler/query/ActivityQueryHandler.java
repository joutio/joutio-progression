package com.joutio.progression.application.handler.query;

import com.joutio.progression.domain.model.ActivityView;
import com.joutio.progression.domain.port.in.GetActivityUseCase;
import com.joutio.progression.domain.query.ActivityQuery;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

/**
 * Handler Axon — activité journalière. Expose le use case historique sur le bus distribué pour
 * que le BFF (surface unique) puisse le lire.
 */
@Component
public class ActivityQueryHandler {

    private final GetActivityUseCase getActivityUseCase;

    public ActivityQueryHandler(GetActivityUseCase getActivityUseCase) {
        this.getActivityUseCase = getActivityUseCase;
    }

    @QueryHandler
    public ActivityView handle(ActivityQuery.GetActivityQuery query) {
        return getActivityUseCase.get(query.userId(), query.from(), query.to());
    }
}
