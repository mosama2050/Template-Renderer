package com.renderer.dto;

public class RenderResponse {
    private Long templateId;
    private String output;

    public RenderResponse() {
    }

    public RenderResponse(Long templateId, String output) {
        this.templateId = templateId;
        this.output = output;
    }

    public Long getTemplateId() {
        return templateId;
    }

    public void setTemplateId(Long templateId) {
        this.templateId = templateId;
    }

    public String getOutput() {
        return output;
    }

    public void setOutput(String output) {
        this.output = output;
    }
}

