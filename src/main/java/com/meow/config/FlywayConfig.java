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

    // Создание SessionFactory в HibernateConfig помечено @DependsOn("flyway"),
        // поэтому стоит явно задать это имя для бина Flyway.
        // Иначе переименование этого метода сломает запуск приложения.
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

        // Выполнение метода migrate() относится к жизненному циклу бина, а не к его конструированию.
            // То есть логика не такая: нужно выполнить migrate(), чтобы получить правильно созданный объект.
            // А такая: когда Spring создаст бин, нужно чтобы он перешёл в состояние started.
            // Поэтому запуск этого метода стоит указать в @Bean(initMethod = "migrate").
        flyway.migrate();

        return flyway;
    }
}