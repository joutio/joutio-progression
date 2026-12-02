package com.joutio.progression.infrastructure.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * Propriétés applicatives de {@code joutio-progression} ({@code app.*}) en record immuable.
 */
@ConfigurationProperties("app")
public record AppProperties(
        @DefaultValue Activity activity) {

    public record Activity(
            @DefaultValue("Europe/Paris") String zone) {
    }
}
