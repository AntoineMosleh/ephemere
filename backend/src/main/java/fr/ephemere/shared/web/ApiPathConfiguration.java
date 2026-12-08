package fr.ephemere.shared.web;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.method.HandlerTypePredicate;
import org.springframework.web.servlet.config.annotation.PathMatchConfigurer;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Serves the application controllers under the {@code /api} server URL of contracts/openapi.yaml,
 * while Actuator stays under {@code /actuator}.
 */
@Configuration(proxyBeanMethods = false)
class ApiPathConfiguration implements WebMvcConfigurer {

    @Override
    public void configurePathMatch(PathMatchConfigurer configurer) {
        configurer.addPathPrefix("/api", HandlerTypePredicate.forBasePackage("fr.ephemere"));
    }
}
