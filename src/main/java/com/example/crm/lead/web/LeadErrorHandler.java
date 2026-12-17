package com.example.crm.lead.web;

import com.example.crm.lead.DuplicateEmailException;
import com.example.crm.lead.InvalidStatusChangeException;
import com.example.crm.lead.LeadNotFoundException;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Translates business exceptions into RFC 9457 Problem Details responses. */
@RestControllerAdvice(assignableTypes = LeadController.class)
class LeadErrorHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ProblemDetail invalidInput(MethodArgumentNotValidException e) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        e.getBindingResult().getFieldErrors()
                .forEach(err -> fieldErrors.putIfAbsent(err.getField(), err.getDefaultMessage()));
        ProblemDetail problem = problem(HttpStatus.BAD_REQUEST, "Invalid lead", "One or more fields are invalid");
        problem.setProperty("fieldErrors", fieldErrors);
        return problem;
    }

    @ExceptionHandler(LeadNotFoundException.class)
    ProblemDetail notFound(LeadNotFoundException e) {
        return problem(HttpStatus.NOT_FOUND, "Lead not found", e.getMessage());
    }

    @ExceptionHandler(DuplicateEmailException.class)
    ProblemDetail duplicate(DuplicateEmailException e) {
        return problem(HttpStatus.CONFLICT, "Duplicate lead", e.getMessage());
    }

    @ExceptionHandler(InvalidStatusChangeException.class)
    ProblemDetail invalidStatusChange(InvalidStatusChangeException e) {
        return problem(HttpStatus.CONFLICT, "Status change not allowed", e.getMessage());
    }

    private static ProblemDetail problem(HttpStatus status, String title, String detail) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setTitle(title);
        return problem;
    }
}
