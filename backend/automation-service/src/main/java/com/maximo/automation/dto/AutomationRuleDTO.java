package com.maximo.automation.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.Instant;

/**
 * DTO: AutomationRuleDTO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AutomationRuleDTO {

    @JsonProperty("ruleId")
    private Long ruleId;

    @JsonProperty("name")
    private String name;

    @JsonProperty("description")
    private String description;

    @JsonProperty("condition")
    private String condition;

    @JsonProperty("action")
    private String action;

    @JsonProperty("enabled")
    private Boolean enabled;

    @JsonProperty("priority")
    private Integer priority;

    @JsonProperty("createdAt")
    private Instant createdAt;

    @JsonProperty("updatedAt")
    private Instant updatedAt;
}
