package com.jira_client.jira_spring.config;

import com.fasterxml.jackson.databind.ObjectMapper; // Importante
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;
import java.util.Base64;

@Configuration
public class JiraConfig {

    @Value("${jira.url}")
    private String jiraUrl;

    @Value("${jira.username}")
    private String username;

    @Value("${jira.token}")
    private String token;

    // DEFINIMOS EL BEAN QUE FALTA
    @Bean
    public ObjectMapper objectMapper() {
        return new ObjectMapper();
    }

    @Bean
    public WebClient jiraWebClient() {
        String authHeader = "Basic " + Base64.getEncoder()
                .encodeToString((username + ":" + token).getBytes());

        return WebClient.builder()
                .baseUrl(jiraUrl)
                .defaultHeader("Authorization", authHeader)
                .defaultHeader("Content-Type", "application/json")
                .build();
    }
}