package com.example.crm.lead.web;

import com.example.crm.lead.Lead;
import com.example.crm.lead.LeadService;
import com.example.crm.lead.LeadStatus;
import com.example.crm.lead.web.LeadDtos.ChangeStatusRequest;
import com.example.crm.lead.web.LeadDtos.CreateLeadRequest;
import com.example.crm.lead.web.LeadDtos.LeadResponse;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/leads")
class LeadController {

    private final LeadService service;

    LeadController(LeadService service) {
        this.service = service;
    }

    @PostMapping
    ResponseEntity<LeadResponse> create(@Valid @RequestBody CreateLeadRequest request) {
        Lead lead = service.create(request.fullName(), request.email(), request.company());
        return ResponseEntity.created(URI.create("/api/leads/" + lead.getId()))
                .body(LeadResponse.from(lead));
    }

    @GetMapping("/{id}")
    LeadResponse get(@PathVariable Long id) {
        return LeadResponse.from(service.get(id));
    }

    @GetMapping
    List<LeadResponse> list(@RequestParam(required = false) LeadStatus status) {
        return service.list(status).stream().map(LeadResponse::from).toList();
    }

    @PatchMapping("/{id}/status")
    LeadResponse changeStatus(@PathVariable Long id, @Valid @RequestBody ChangeStatusRequest request) {
        return LeadResponse.from(service.changeStatus(id, request.status()));
    }
}
