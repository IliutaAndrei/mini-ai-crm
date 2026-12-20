package com.example.crm.lead;

public class LeadNotFoundException extends RuntimeException {
    public LeadNotFoundException(Long id) {
        super("No lead with id " + id);
    }
}
