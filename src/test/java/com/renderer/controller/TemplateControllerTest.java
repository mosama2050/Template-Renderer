package com.renderer.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.renderer.dto.RenderRequest;
import com.renderer.dto.RenderResponse;
import com.renderer.dto.TemplateResponse;
import com.renderer.exception.TemplateNotFoundException;
import com.renderer.service.TemplateService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TemplateController.class)
class TemplateControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private TemplateService templateService;

    @Test
    void getTemplate_Success() throws Exception {
        // Arrange
        Map<String, String> variables = new HashMap<>();
        variables.put("receiverName", "");
        variables.put("senderName", "");
        TemplateResponse response = new TemplateResponse(1L, "email", variables);

        when(templateService.getTemplateById(1L)).thenReturn(response);

        // Act & Assert
        mockMvc.perform(get("/templates/1"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("email"))
                .andExpect(jsonPath("$.variables.receiverName").value(""))
                .andExpect(jsonPath("$.variables.senderName").value(""));
    }

    @Test
    void getTemplate_NotFound() throws Exception {
        // Arrange
        when(templateService.getTemplateById(999L)).thenThrow(new TemplateNotFoundException(999L));

        // Act & Assert
        mockMvc.perform(get("/templates/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void renderTemplate_Success() throws Exception {
        // Arrange
        Map<String, String> variables = new HashMap<>();
        variables.put("receiverName", "Mohamed");
        variables.put("senderName", "Osama");
        RenderRequest request = new RenderRequest(variables);
        RenderResponse response = new RenderResponse(1L, "hello Mohamed, thanks Osama");

        when(templateService.renderTemplate(eq(1L), any(Map.class))).thenReturn(response);

        // Act & Assert
        mockMvc.perform(post("/templates/1/render")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.templateId").value(1))
                .andExpect(jsonPath("$.output").value("hello Mohamed, thanks Osama"));
    }

    @Test
    void renderTemplate_TemplateNotFound() throws Exception {
        // Arrange
        Map<String, String> variables = new HashMap<>();
        variables.put("receiverName", "Mohamed");
        variables.put("senderName", "Osama");
        RenderRequest request = new RenderRequest(variables);

        when(templateService.renderTemplate(eq(999L), any(Map.class)))
                .thenThrow(new TemplateNotFoundException(999L));

        // Act & Assert
        mockMvc.perform(post("/templates/999/render")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void renderTemplate_MissingVariable() throws Exception {
        // Arrange
        Map<String, String> variables = new HashMap<>();
        variables.put("receiverName", "Mohamed");
        // Missing senderName
        RenderRequest request = new RenderRequest(variables);

        when(templateService.renderTemplate(eq(1L), any(Map.class)))
                .thenThrow(new IllegalArgumentException("Missing required variable: senderName"));

        // Act & Assert
        mockMvc.perform(post("/templates/1/render")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists())
                .andExpect(jsonPath("$.error").value("Missing required variable: senderName"));
    }

    @Test
    void renderTemplate_EmptyVariables() throws Exception {
        // Arrange
        Map<String, String> variables = new HashMap<>();
        RenderRequest request = new RenderRequest(variables);

        when(templateService.renderTemplate(eq(1L), any(Map.class)))
                .thenThrow(new IllegalArgumentException("No variables provided for rendering"));

        // Act & Assert
        mockMvc.perform(post("/templates/1/render")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void renderTemplate_ValidComplexTemplate() throws Exception {
        // Arrange
        Map<String, String> variables = new HashMap<>();
        variables.put("userName", "Ali");
        variables.put("orderId", "12345");
        variables.put("status", "shipped");
        RenderRequest request = new RenderRequest(variables);
        RenderResponse response = new RenderResponse(3L, "Dear Ali, your order 12345 has been shipped.");

        when(templateService.renderTemplate(eq(3L), any(Map.class))).thenReturn(response);

        // Act & Assert
        mockMvc.perform(post("/templates/3/render")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.templateId").value(3))
                .andExpect(jsonPath("$.output").value("Dear Ali, your order 12345 has been shipped."));
    }
}

