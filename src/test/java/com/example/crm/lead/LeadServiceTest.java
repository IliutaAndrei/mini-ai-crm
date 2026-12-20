package com.example.crm.lead;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;

class LeadServiceTest {

    private final LeadRepository leads = mock(LeadRepository.class);
    private final LeadService service = new LeadService(leads);

    @Test
    void duplicateCaughtByDatabaseIsReportedAsDuplicateEmail() {
        // Simulates losing the race: the check saw no duplicate, then another request saved first.
        when(leads.existsByEmailIgnoreCase("ana@acme.com")).thenReturn(false);
        when(leads.saveAndFlush(any(Lead.class))).thenThrow(new DataIntegrityViolationException("unique"));

        assertThatThrownBy(() -> service.create("Ana", "ana@acme.com", null))
                .isInstanceOf(DuplicateEmailException.class);
    }
}
