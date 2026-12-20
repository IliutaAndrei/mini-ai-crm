package com.example.crm.lead;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

/**
 * The service's "exists?" check cannot stop two simultaneous requests (check-then-act race).
 * Only the database can, so this test bypasses the service and checks the constraint itself.
 */
@DataJpaTest
class LeadRepositoryTest {

    @Autowired
    private LeadRepository leads;

    @Test
    void databaseRejectsSameEmailRegardlessOfCase() {
        leads.saveAndFlush(new Lead("Ana Popescu", "ana@acme.com", null));

        assertThatThrownBy(() -> leads.saveAndFlush(new Lead("Ana P.", "ANA@Acme.com", null)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
