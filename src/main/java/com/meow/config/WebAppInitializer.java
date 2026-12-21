package com.meow.config;

import org.jspecify.annotations.Nullable;
import org.springframework.web.servlet.support.AbstractAnnotationConfigDispatcherServletInitializer;

public class WebAppInitializer extends AbstractAnnotationConfigDispatcherServletInitializer {

    // Сейчас весь проект (веб-слой и сервисы с БД) поднимается в одном Servlet-контексте.
        // Можно разделить зоны ответственности: вынести бизнес-логику, DAO и конфиги БД в root-контекст,
        // а в WebConfig оставить только контроллеры.
    @Override
    protected Class<?> @Nullable [] getRootConfigClasses() {
        return null;
    }

    @Override
    protected Class<?> @Nullable [] getServletConfigClasses() {
        return new Class<?>[]{WebConfig.class};
    }

    @Override
    protected String[] getServletMappings() {
        return new String[]{"/"};
    }
}