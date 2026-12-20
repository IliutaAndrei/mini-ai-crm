package com.example.crm.lead;

public class DuplicateEmailException extends RuntimeException {
    public DuplicateEmailException(String email) {
        super("A lead with email " + email + " already exists");
    }
}
