package com.showtime.notification_service.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.spring6.templateresolver.SpringResourceTemplateResolver;
import org.thymeleaf.templatemode.TemplateMode;

import java.nio.charset.StandardCharsets;

/**
 * Mail and Thymeleaf template configuration.
 *
 * Configures:
 *  - Thymeleaf template engine for HTML emails
 *  - Template resolver pointing to /resources/templates/email/
 */
@Configuration
public class MailConfig {

    @Value("${notification.email.from-address:noreply@showtime.com}")
    private String fromAddress;

    @Value("${notification.email.from-name:ShowTime}")
    private String fromName;

    /**
     * Template resolver for email HTML templates.
     * Templates are located in:
     * src/main/resources/templates/email/
     */
    @Bean
    public SpringResourceTemplateResolver emailTemplateResolver() {
        SpringResourceTemplateResolver resolver =
                new SpringResourceTemplateResolver();
        resolver.setPrefix("classpath:/templates/email/");
        resolver.setSuffix(".html");
        resolver.setTemplateMode(TemplateMode.HTML);
        resolver.setCharacterEncoding(
                StandardCharsets.UTF_8.name());
        resolver.setCacheable(false);   // Disable cache in dev
        resolver.setOrder(1);
        resolver.setCheckExistence(true);
        return resolver;
    }

    /**
     * Thymeleaf template engine for email rendering.
     */
    @Bean
    public SpringTemplateEngine emailTemplateEngine() {
        SpringTemplateEngine engine = new SpringTemplateEngine();
        engine.addTemplateResolver(emailTemplateResolver());
        engine.setEnableSpringELCompiler(true);
        return engine;
    }

    public String getFromAddress() { return fromAddress; }
    public String getFromName()    { return fromName; }
}