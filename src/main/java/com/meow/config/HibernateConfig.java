package com.meow.config;

import lombok.RequiredArgsConstructor;
import org.hibernate.SessionFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.DependsOn;
import org.springframework.core.env.Environment;
import org.springframework.dao.annotation.PersistenceExceptionTranslationPostProcessor;
import org.springframework.orm.jpa.hibernate.HibernateExceptionTranslator;
import org.springframework.orm.jpa.hibernate.HibernateTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@Configuration
@EnableTransactionManagement
@RequiredArgsConstructor
public class HibernateConfig {

    private final Environment environment;

    // Лучше использовать LocalSessionFactoryBean — это более стандартный способ для приложений на Spring.
        // LocalSessionFactoryBean позволяет сканировать пакеты с сущностями (setPackagesToScan)
        // без ручного перечисления в hibernate.cfg.xml
        // и нативно принимает DataSource (например, HikariCP) вместо встроенного пула Hibernate.
    @Bean
    @DependsOn("flyway")
    public SessionFactory sessionFactory() {
        return new org.hibernate.cfg.Configuration()
                .configure()

                // Можно вынести все строки в константы или использовать готовые из AvailableSettings.
                .setProperty("hibernate.connection.url", environment.getRequiredProperty("db.url"))
                .setProperty("hibernate.connection.username", environment.getRequiredProperty("db.username"))
                .setProperty("hibernate.connection.password", environment.getRequiredProperty("db.password"))
                .setProperty("hibernate.current_session_context_class", "org.springframework.orm.jpa.hibernate.SpringSessionContext")
                .buildSessionFactory();
    }

    @Bean
    public HibernateTransactionManager transactionManager(SessionFactory sessionFactory) {
        HibernateTransactionManager manager = new HibernateTransactionManager();
        manager.setAutodetectDataSource(false);
        manager.setSessionFactory(sessionFactory);

        return manager;
    }

    @Bean
    public HibernateExceptionTranslator hibernateExceptionTranslator() {
        return new HibernateExceptionTranslator();
    }

    @Bean
    public static PersistenceExceptionTranslationPostProcessor persistenceExceptionTranslationPostProcessor() {
        return new PersistenceExceptionTranslationPostProcessor();
    }
}