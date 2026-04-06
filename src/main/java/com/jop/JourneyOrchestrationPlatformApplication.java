package com.jop;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.web.reactive.function.client.WebClient;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.License;

/**
 * Journey Orchestration Platform - Aplicação Principal
 * 
 * Plataforma de orquestração de jornadas de negócio enterprise
 * Combina iPaaS + Workflow Engine + Event-Driven Architecture
 */
@SpringBootApplication
@EnableAsync
public class JourneyOrchestrationPlatformApplication {

    public static void main(String[] args) {
        SpringApplication.run(JourneyOrchestrationPlatformApplication.class, args);
    }

    @Bean
    public WebClient.Builder webClientBuilder() {
        return WebClient.builder();
    }

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
            .info(new Info()
                .title("Journey Orchestration Platform API")
                .description("Enterprise-grade journey orchestration and integration platform\n\n" +
                           "Recursos principais:\n" +
                           "- Orquestração de jornadas multi-domínio\n" +
                           "- Integração com múltiplos sistemas (iPaaS)\n" +
                           "- Event-driven architecture (Kafka)\n" +
                           "- Saga pattern para transações distribuídas\n" +
                           "- Observabilidade completa (OpenTelemetry)")
                .version("1.0.0")
                .contact(new Contact()
                    .name("JOP Platform Team")
                    .email("platform@jop.com"))
                .license(new License()
                    .name("Apache 2.0")
                    .url("https://www.apache.org/licenses/LICENSE-2.0.html")));
    }
}
