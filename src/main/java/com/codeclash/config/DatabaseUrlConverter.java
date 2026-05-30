package com.codeclash.config;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

import java.util.HashMap;
import java.util.Map;

/**
 * Render injects DATABASE_URL as "postgres://user:pass@host/db".
 * Spring/JDBC needs "jdbc:postgresql://user:pass@host/db".
 * This EnvironmentPostProcessor rewrites it at startup so no manual
 * env-var massaging is required in the Render dashboard.
 */
public class DatabaseUrlConverter implements EnvironmentPostProcessor {

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment env, SpringApplication app) {
        String url = env.getProperty("DATABASE_URL");
        if (url != null && url.startsWith("postgres://")) {
            String jdbc = "jdbc:postgresql" + url.substring("postgres".length());
            Map<String, Object> props = new HashMap<>();
            props.put("spring.datasource.url", jdbc);
            env.getPropertySources().addFirst(new MapPropertySource("renderDbUrl", props));
        }
    }
}
