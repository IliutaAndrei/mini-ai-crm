package com.example.crm.lead;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.Locale;

@Entity
@Table(name = "leads")
public class Lead {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String fullName;

    @Column(nullable = false)
    private String email;

    /** Lower-cased email; its UNIQUE constraint is what really prevents duplicates under concurrency. */
    @Column(name = "email_key", nullable = false, unique = true, updatable = false)
    private String emailKey;

    private String company;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private LeadStatus status;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    protected Lead() {
        // required by JPA
    }

    public Lead(String fullName, String email, String company) {
        this.fullName = fullName;
        this.email = email;
        this.emailKey = email.toLowerCase(Locale.ROOT);
        this.company = company;
        this.status = LeadStatus.NEW;
        this.createdAt = Instant.now();
    }

    /** Applies a status change; the caller must have checked {@link LeadStatus#canChangeTo}. */
    void changeStatus(LeadStatus target) {
        this.status = target;
    }

    public Long getId() { return id; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getCompany() { return company; }
    public LeadStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
}
