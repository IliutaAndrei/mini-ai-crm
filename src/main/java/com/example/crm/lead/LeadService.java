package com.example.crm.lead;

import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class LeadService {

    private final LeadRepository leads;

    public LeadService(LeadRepository leads) {
        this.leads = leads;
    }

    public Lead create(String fullName, String email, String company) {
        // Fast path with a clear error; the UNIQUE constraint on email_key covers the concurrent case.
        if (leads.existsByEmailIgnoreCase(email)) {
            throw new DuplicateEmailException(email);
        }
        try {
            // saveAndFlush runs the INSERT now, so a constraint violation surfaces here and not at commit.
            return leads.saveAndFlush(new Lead(fullName, email, company));
        } catch (DataIntegrityViolationException e) {
            throw new DuplicateEmailException(email);
        }
    }

    @Transactional(readOnly = true)
    public Lead get(Long id) {
        return leads.findById(id).orElseThrow(() -> new LeadNotFoundException(id));
    }

    @Transactional(readOnly = true)
    public List<Lead> list(LeadStatus status) {
        return status == null ? leads.findAll() : leads.findByStatus(status);
    }

    public Lead changeStatus(Long id, LeadStatus target) {
        Lead lead = get(id);
        if (!lead.getStatus().canChangeTo(target)) {
            throw new InvalidStatusChangeException(lead.getStatus(), target);
        }
        lead.changeStatus(target);
        return lead; // managed entity: the change is flushed when the transaction commits
    }
}
