package com.renderer.dto;

import java.util.Map;

public class RenderRequest {
    private Map<String, String> variables;

    public RenderRequest() {
    }

    public RenderRequest(Map<String, String> variables) {
        this.variables = variables;
    }

    public Map<String, String> getVariables() {
        return variables;
    }

    public void setVariables(Map<String, String> variables) {
        this.variables = variables;
    }
}

