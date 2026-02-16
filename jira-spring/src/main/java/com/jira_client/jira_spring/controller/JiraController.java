package com.jira_client.jira_spring.controller;

import com.jira_client.jira_spring.model.dto.JiraIssueDTO;
import com.jira_client.jira_spring.service.JiraService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/jira")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:3000")
public class JiraController {

    private final JiraService jiraService;

    @GetMapping("/issues/{projectKey}")
    public List<JiraIssueDTO> getAllIssues(@PathVariable String projectKey) {
        return jiraService.getCleanIssues(projectKey);
    }

    // ESTO ES LO QUE TE PIDIERON: Datos listos para gráficos
    @GetMapping("/stats/{projectKey}")
    public Map<String, Long> getStats(@PathVariable String projectKey) {
        List<JiraIssueDTO> issues = jiraService.getCleanIssues(projectKey);
        
        // Agrupamos por estado y contamos cuántos hay de cada uno
        return issues.stream()
                .collect(Collectors.groupingBy(JiraIssueDTO::getStatus, Collectors.counting()));
    }

    @GetMapping("/test")
    public String test() {
        return "El servidor responde correctamente";
    }
}