package com.example.buscaCep.config;

import org.h2.server.web.JakartaWebServlet;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class H2ConsoleConfig {

    @Bean
    @ConditionalOnProperty(prefix = "spring.h2.console", name = "enabled", havingValue = "true")
    public ServletRegistrationBean<JakartaWebServlet> h2ConsoleServlet(
            @Value("${spring.h2.console.path:/h2-console}") String consolePath) {
        String mapping = consolePath.endsWith("/") ? consolePath + "*" : consolePath + "/*";
        ServletRegistrationBean<JakartaWebServlet> registrationBean = new ServletRegistrationBean<>(
                new JakartaWebServlet(), mapping);
        registrationBean.addInitParameter("-webAllowOthers", "false");
        registrationBean.addInitParameter("-trace", "false");
        return registrationBean;
    }
}
