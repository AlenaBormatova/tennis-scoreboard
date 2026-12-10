package com.meow.config;

import org.hibernate.SessionFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.DependsOn;
import org.springframework.core.env.Environment;

@Configuration
public class HibernateConfig {

    private final Environment environment;

    public HibernateConfig(Environment environment) {
        this.environment = environment;
    }

    @Bean
    @DependsOn("flyway")
    public SessionFactory sessionFactory() {
        return new org.hibernate.cfg.Configuration()
                .configure()
                .setProperty("hibernate.connection.url", environment.getRequiredProperty("db.url"))
                .setProperty("hibernate.connection.username", environment.getRequiredProperty("db.username"))
                .setProperty("hibernate.connection.password", environment.getRequiredProperty("db.password"))
                .buildSessionFactory();
    }
}