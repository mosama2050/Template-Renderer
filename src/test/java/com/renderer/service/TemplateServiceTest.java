package com.renderer.service;

import com.renderer.dto.RenderResponse;
import com.renderer.dto.TemplateResponse;
import com.renderer.entity.Template;
import com.renderer.exception.TemplateNotFoundException;
import com.renderer.repository.TemplateRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TemplateServiceTest {

    @Mock
    private TemplateRepository templateRepository;

    @InjectMocks
    private TemplateService templateService;

    private Template sampleTemplate;

    @BeforeEach
    void setUp() {
        sampleTemplate = new Template();
        sampleTemplate.setId(1L);
        sampleTemplate.setName("email");
        sampleTemplate.setBody("hello <receiverName>, thanks <senderName>");
    }

    @Test
    void getTemplateById_Success() {
        // Arrange
        when(templateRepository.findById(1L)).thenReturn(Optional.of(sampleTemplate));

        // Act
        TemplateResponse response = templateService.getTemplateById(1L);

        // Assert
        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("email", response.getName());
        assertNotNull(response.getVariables());
        assertEquals(2, response.getVariables().size());
        assertTrue(response.getVariables().containsKey("receiverName"));
        assertTrue(response.getVariables().containsKey("senderName"));
        verify(templateRepository, times(1)).findById(1L);
    }

    @Test
    void getTemplateById_NotFound() {
        // Arrange
        when(templateRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(TemplateNotFoundException.class, () -> {
            templateService.getTemplateById(999L);
        });
        verify(templateRepository, times(1)).findById(999L);
    }

    @Test
    void renderTemplate_Success() {
        // Arrange
        when(templateRepository.findById(1L)).thenReturn(Optional.of(sampleTemplate));
        Map<String, String> variables = new HashMap<>();
        variables.put("receiverName", "Mohamed");
        variables.put("senderName", "Osama");

        // Act
        RenderResponse response = templateService.renderTemplate(1L, variables);

        // Assert
        assertNotNull(response);
        assertEquals(1L, response.getTemplateId());
        assertEquals("hello Mohamed, thanks Osama", response.getOutput());
        verify(templateRepository, times(1)).findById(1L);
    }

    @Test
    void renderTemplate_MissingVariable() {
        // Arrange
        when(templateRepository.findById(1L)).thenReturn(Optional.of(sampleTemplate));
        Map<String, String> variables = new HashMap<>();
        variables.put("receiverName", "Mohamed");
        // Missing senderName

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            templateService.renderTemplate(1L, variables);
        });
        assertTrue(exception.getMessage().contains("Missing required variable"));
        verify(templateRepository, times(1)).findById(1L);
    }

    @Test
    void renderTemplate_NoVariablesProvided() {
        // Arrange
        when(templateRepository.findById(1L)).thenReturn(Optional.of(sampleTemplate));

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            templateService.renderTemplate(1L, null);
        });
        verify(templateRepository, times(1)).findById(1L);
    }

    @Test
    void renderTemplate_EmptyVariablesMap() {
        // Arrange
        when(templateRepository.findById(1L)).thenReturn(Optional.of(sampleTemplate));
        Map<String, String> variables = new HashMap<>();

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            templateService.renderTemplate(1L, variables);
        });
        verify(templateRepository, times(1)).findById(1L);
    }

    @Test
    void renderTemplate_TemplateNotFound() {
        // Arrange
        when(templateRepository.findById(999L)).thenReturn(Optional.empty());
        Map<String, String> variables = new HashMap<>();
        variables.put("receiverName", "Mohamed");
        variables.put("senderName", "Osama");

        // Act & Assert
        assertThrows(TemplateNotFoundException.class, () -> {
            templateService.renderTemplate(999L, variables);
        });
        verify(templateRepository, times(1)).findById(999L);
    }

    @Test
    void extractVariables_MultipleVariables() {
        // Arrange
        Template template = new Template();
        template.setId(2L);
        template.setName("sms");
        template.setBody("Your OTP is <otpCode>. Valid for <validityMinutes> minutes.");
        when(templateRepository.findById(2L)).thenReturn(Optional.of(template));

        // Act
        TemplateResponse response = templateService.getTemplateById(2L);

        // Assert
        assertNotNull(response);
        assertEquals(2, response.getVariables().size());
        assertTrue(response.getVariables().containsKey("otpCode"));
        assertTrue(response.getVariables().containsKey("validityMinutes"));
    }

    @Test
    void extractVariables_NoVariables() {
        // Arrange
        Template template = new Template();
        template.setId(3L);
        template.setName("plain");
        template.setBody("This is a plain template with no variables.");
        when(templateRepository.findById(3L)).thenReturn(Optional.of(template));

        // Act
        TemplateResponse response = templateService.getTemplateById(3L);

        // Assert
        assertNotNull(response);
        assertEquals(0, response.getVariables().size());
    }

    @Test
    void renderTemplate_WithExtraVariables() {
        // Arrange
        when(templateRepository.findById(1L)).thenReturn(Optional.of(sampleTemplate));
        Map<String, String> variables = new HashMap<>();
        variables.put("receiverName", "Mohamed");
        variables.put("senderName", "Osama");
        variables.put("extraVar", "Extra"); // Extra variable not in template

        // Act
        RenderResponse response = templateService.renderTemplate(1L, variables);

        // Assert
        assertNotNull(response);
        assertEquals("hello Mohamed, thanks Osama", response.getOutput());
    }
}

