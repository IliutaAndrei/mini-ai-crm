package com.example.crm.lead.web;

import com.example.crm.lead.Lead;
import com.example.crm.lead.LeadStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;

/** Request and response shapes of the lead API, kept separate from the JPA entity. */
final class LeadDtos {

    private LeadDtos() {
    }

    record CreateLeadRequest(
            @NotBlank String fullName,
            @NotBlank @Email String email,
            String company) {
    }

    record ChangeStatusRequest(@NotNull LeadStatus status) {
    }

    record LeadResponse(
            Long id,
            String fullName,
            String email,
            String company,
            LeadStatus status,
            Instant createdAt) {

        static LeadResponse from(Lead lead) {
            return new LeadResponse(lead.getId(), lead.getFullName(), lead.getEmail(),
                    lead.getCompany(), lead.getStatus(), lead.getCreatedAt());
        }
    }
}
