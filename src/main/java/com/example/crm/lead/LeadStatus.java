package com.example.crm.lead;

import java.util.Map;
import java.util.Set;

/**
 * Lifecycle of a lead. QUALIFIED and DISQUALIFIED are final.
 * Any change not listed here is forbidden, including "changing" to the same status.
 */
public enum LeadStatus {
    NEW, CONTACTED, QUALIFIED, DISQUALIFIED;

    private static final Map<LeadStatus, Set<LeadStatus>> ALLOWED = Map.of(
            NEW, Set.of(CONTACTED, DISQUALIFIED),
            CONTACTED, Set.of(QUALIFIED, DISQUALIFIED),
            QUALIFIED, Set.of(),
            DISQUALIFIED, Set.of());

    public boolean canChangeTo(LeadStatus target) {
        return ALLOWED.get(this).contains(target);
    }
}
