package com.example.crm.lead;

public class InvalidStatusChangeException extends RuntimeException {
    public InvalidStatusChangeException(LeadStatus from, LeadStatus to) {
        super("Cannot change lead status from " + from + " to " + to);
    }
}
