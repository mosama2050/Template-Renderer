package com.renderer.dto;

import java.util.Map;

public class TemplateResponse {
    private Long id;
    private String name;
    private Map<String, String> variables;

    public TemplateResponse() {
    }

    public TemplateResponse(Long id, String name, Map<String, String> variables) {
        this.id = id;
        this.name = name;
        this.variables = variables;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Map<String, String> getVariables() {
        return variables;
    }

    public void setVariables(Map<String, String> variables) {
        this.variables = variables;
    }
}

