package com.meow.config;

import org.flywaydb.core.Flyway;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;

@Configuration
public class FlywayConfig {

    private final Environment environment;

    public FlywayConfig(Environment environment) {
        this.environment = environment;
    }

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