package com.meow.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.DefaultServletHandlerConfigurer;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@EnableWebMvc
@ComponentScan("com.meow") // Веб-конфигурация отвечает только за слой представления (контроллеры, обработчики исключений),
        // поэтому сканировать стоит только эти пакеты, а не весь проект целиком.
        // Общее сканирование (сервисы, репозитории, конфиги БД) лучше вынести в корневую конфигурацию,
        // чтобы чётко разделять слои приложения.
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void configureDefaultServletHandling(DefaultServletHandlerConfigurer configurer) {
        configurer.enable();
    }
}