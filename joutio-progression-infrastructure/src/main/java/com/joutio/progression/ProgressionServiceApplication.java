package com.joutio.progression;

import com.joutio.progression.infrastructure.properties.AppProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

/**
 * Profile Service Application
 */
@SpringBootApplication
@EnableConfigurationProperties(AppProperties.class)
public class ProgressionServiceApplication {

    static void main(String[] args) {
        SpringApplication.run(ProgressionServiceApplication.class, args);
    }
}
