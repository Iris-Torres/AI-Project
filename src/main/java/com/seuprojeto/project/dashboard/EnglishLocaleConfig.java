package com.seuprojeto.project.dashboard;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.i18n.FixedLocaleResolver;

import java.util.Locale;

/**
 * Always uses English for the web pages, whatever language the browser asks for.
 * Without this, numbers on the dashboard follow the browser language (e.g. "6,8" in Portuguese).
 */
@Configuration
public class EnglishLocaleConfig {

    @Bean(name = "localeResolver")
    public LocaleResolver localeResolver() {
        return new FixedLocaleResolver(Locale.ENGLISH);
    }
}