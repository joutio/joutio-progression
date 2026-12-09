package com.joutio.progression.infrastructure.config;

import com.joutio.progression.infrastructure.properties.AppProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.ZoneId;

/** Le fuseau qui découpe les jours joués ({@code app.activity.zone}). */
@Configuration
public class ActivityZoneConfiguration {

    @Bean
    public ZoneId activityZone(AppProperties properties) {
        return ZoneId.of(properties.activity().zone());
    }
}
