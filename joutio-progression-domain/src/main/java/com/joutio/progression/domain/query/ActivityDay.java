package com.joutio.progression.domain.query;

import org.jmolecules.architecture.cqrs.QueryModel;
import java.time.LocalDate;

/** Nombre de parties jouées par un joueur sur une journée. */
@QueryModel
public record ActivityDay(LocalDate date, int games) {
}
