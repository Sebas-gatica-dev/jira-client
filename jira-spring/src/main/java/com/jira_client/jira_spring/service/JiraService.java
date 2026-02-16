package com.jira_client.jira_spring.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper; // Necesitamos esto
import com.jira_client.jira_spring.model.dto.JiraIssueDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class JiraService {

    private final WebClient jiraWebClient;
    private final ObjectMapper objectMapper; // Spring ya lo tiene configurado por defecto

    public List<JiraIssueDTO> getCleanIssues(String projectKey) {
        String jql = "project = " + projectKey + " ORDER BY created DESC";
        log.info("Iniciando petición a Jira. Proyecto: {}", projectKey);

        try {
            // CAMBIO CLAVE: Pedimos String en lugar de JsonNode
            String rawJson = jiraWebClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/rest/api/3/search/jql")
                            .queryParam("jql", jql)
                            .queryParam("maxResults", 50)
                            .queryParam("fields", "summary,status,priority,created")
                            .build())
                    .retrieve()
                    .bodyToMono(String.class) 
                    .block();

            // Convertimos el String a JsonNode manualmente
            JsonNode response = objectMapper.readTree(rawJson);

            List<JiraIssueDTO> issues = new ArrayList<>();
            if (response != null && response.has("issues")) {
                response.get("issues").forEach(issue -> {
                    issues.add(JiraIssueDTO.builder()
                            .id(issue.get("id").asText())
                            .key(issue.get("key").asText())
                            .summary(issue.path("fields").path("summary").asText("Sin título"))
                            .status(issue.path("fields").path("status").path("name").asText("Sin estado"))
                            .priority(issue.path("fields").path("priority").path("name").asText("Medium"))
                            .created(issue.path("fields").path("created").asText(""))
                            .build());
                });
            }
            log.info("Se procesaron {} tickets correctamente.", issues.size());
            return issues;

        } catch (Exception e) {
            log.error("Error procesando datos de Jira: {}", e.getMessage());
            throw new RuntimeException("Error interno: " + e.getMessage());
        }
    }
}