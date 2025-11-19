package com.renderer.controller;

import com.renderer.dto.RenderRequest;
import com.renderer.dto.RenderResponse;
import com.renderer.dto.TemplateResponse;
import com.renderer.exception.TemplateNotFoundException;
import com.renderer.service.TemplateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/templates")
@Tag(name = "Template API", description = "APIs for template management and rendering")
public class TemplateController {

    private final TemplateService templateService;

    public TemplateController(TemplateService templateService) {
        this.templateService = templateService;
    }

    /**
     * GET /templates/{id}
     * Returns template details with extracted variables
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get template by ID", description = "Retrieves a template and extracts its variables")
    public ResponseEntity<?> getTemplate(@PathVariable Long id) {
        try {
            TemplateResponse response = templateService.getTemplateById(id);
            return ResponseEntity.ok(response);
        } catch (TemplateNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(createErrorResponse(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("An error occurred while retrieving the template"));
        }
    }

    /**
     * POST /templates/{id}/render
     * Renders a template with provided variables
     */
    @PostMapping("/{id}/render")
    @Operation(summary = "Render template", description = "Renders a template by replacing placeholders with provided variables")
    public ResponseEntity<?> renderTemplate(@PathVariable Long id, @RequestBody RenderRequest request) {
        try {
            RenderResponse response = templateService.renderTemplate(id, request.getVariables());
            return ResponseEntity.ok(response);
        } catch (TemplateNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(createErrorResponse(e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(createErrorResponse(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("An error occurred while rendering the template"));
        }
    }

    /**
     * Helper method to create error response
     */
    private Map<String, String> createErrorResponse(String message) {
        Map<String, String> error = new HashMap<>();
        error.put("error", message);
        return error;
    }
}

