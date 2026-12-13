package com.meow.config;

import lombok.RequiredArgsConstructor;
import org.flywaydb.core.Flyway;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

@Configuration
@RequiredArgsConstructor
public class FlywayConfig {

    private final Environment environment;

    @Bean
    public Flyway flyway() {
        Flyway flyway = Flyway.configure()
                .dataSource(
                        environment.getRequiredProperty("db.url"),
                        environment.getRequiredProperty("db.username"),
                        environment.getRequiredProperty("db.password")
                )
                .locations("classpath:db/migration")
                .load();

        flyway.migrate();

        return flyway;
    }
}