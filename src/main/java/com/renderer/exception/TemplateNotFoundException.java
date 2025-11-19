package com.renderer.exception;

public class TemplateNotFoundException extends RuntimeException {
    
    public TemplateNotFoundException(Long id) {
        super("Template not found with id: " + id);
    }
    
    public TemplateNotFoundException(String message) {
        super(message);
    }
}

