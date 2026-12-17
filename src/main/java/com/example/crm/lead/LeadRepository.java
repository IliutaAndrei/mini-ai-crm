package com.example.crm.lead;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LeadRepository extends JpaRepository<Lead, Long> {

    boolean existsByEmailIgnoreCase(String email);

    List<Lead> findByStatus(LeadStatus status);
}
