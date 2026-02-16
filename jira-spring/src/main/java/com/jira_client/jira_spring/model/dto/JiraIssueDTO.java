package com.jira_client.jira_spring.model.dto;


import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class JiraIssueDTO {
    private String id;
    private String key;
    private String summary;
    private String status;
    private String priority;
    private String created;
}