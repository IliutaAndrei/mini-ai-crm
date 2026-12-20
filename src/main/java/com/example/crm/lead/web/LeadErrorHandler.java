package com.example.crm.lead.web;

import com.example.crm.lead.DuplicateEmailException;
import com.example.crm.lead.InvalidStatusChangeException;
import com.example.crm.lead.LeadNotFoundException;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.exc.MismatchedInputException;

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

    /** A value Jackson cannot convert (e.g. an unknown status) is reported like any other invalid field. */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    ProblemDetail unreadable(HttpMessageNotReadableException e) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        if (e.getCause() instanceof MismatchedInputException mismatch && !mismatch.getPath().isEmpty()) {
            JacksonException.Reference last = mismatch.getPath().getLast();
            fieldErrors.put(last.getPropertyName(), "has an invalid value");
        }
        ProblemDetail problem = problem(HttpStatus.BAD_REQUEST, "Invalid lead", "The request body could not be read");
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
