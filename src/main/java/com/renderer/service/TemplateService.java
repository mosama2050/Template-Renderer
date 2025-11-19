package com.renderer.service;

import com.renderer.dto.RenderResponse;
import com.renderer.dto.TemplateResponse;
import com.renderer.entity.Template;
import com.renderer.exception.TemplateNotFoundException;
import com.renderer.repository.TemplateRepository;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class TemplateService {

    private final TemplateRepository templateRepository;
    private static final Pattern VARIABLE_PATTERN = Pattern.compile("<(\\w+)>");

    public TemplateService(TemplateRepository templateRepository) {
        this.templateRepository = templateRepository;
    }

    /**
     * Retrieves a template by ID and extracts variables from the template body
     */
    public TemplateResponse getTemplateById(Long id) {
        Template template = templateRepository.findById(id)
                .orElseThrow(() -> new TemplateNotFoundException(id));

        Map<String, String> variables = extractVariables(template.getBody());

        return new TemplateResponse(template.getId(), template.getName(), variables);
    }

    /**
     * Renders a template by replacing placeholders with provided variables
     */
    public RenderResponse renderTemplate(Long id, Map<String, String> providedVariables) {
        Template template = templateRepository.findById(id)
                .orElseThrow(() -> new TemplateNotFoundException(id));

        // Extract required variables from template
        Map<String, String> requiredVariables = extractVariables(template.getBody());

        // Validate that all required variables are provided
        validateVariables(requiredVariables, providedVariables);

        // Replace placeholders with actual values
        String output = replaceVariables(template.getBody(), providedVariables);

        return new RenderResponse(template.getId(), output);
    }

    /**
     * Extracts all variables (placeholders) from the template body
     */
    private Map<String, String> extractVariables(String templateBody) {
        Map<String, String> variables = new HashMap<>();
        Matcher matcher = VARIABLE_PATTERN.matcher(templateBody);

        while (matcher.find()) {
            String variableName = matcher.group(1);
            variables.put(variableName, "");
        }

        return variables;
    }

    /**
     * Validates that all required variables are provided
     */
    private void validateVariables(Map<String, String> required, Map<String, String> provided) {
        if (provided == null || provided.isEmpty()) {
            throw new IllegalArgumentException("No variables provided for rendering");
        }

        for (String requiredVar : required.keySet()) {
            if (!provided.containsKey(requiredVar)) {
                throw new IllegalArgumentException("Missing required variable: " + requiredVar);
            }
        }
    }

    /**
     * Replaces all placeholders in the template with actual values
     */
    private String replaceVariables(String templateBody, Map<String, String> variables) {
        String output = templateBody;

        for (Map.Entry<String, String> entry : variables.entrySet()) {
            String placeholder = "<" + entry.getKey() + ">";
            String value = entry.getValue() != null ? entry.getValue() : "";
            output = output.replace(placeholder, value);
        }

        return output;
    }
}

