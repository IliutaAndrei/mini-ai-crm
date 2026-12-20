package com.example.crm.lead;

import static com.example.crm.lead.LeadStatus.CONTACTED;
import static com.example.crm.lead.LeadStatus.DISQUALIFIED;
import static com.example.crm.lead.LeadStatus.NEW;
import static com.example.crm.lead.LeadStatus.QUALIFIED;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.Set;
import java.util.stream.Stream;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Checks all 16 from/to pairs, not just the ones the Cucumber scenarios happen to use.
 */
class LeadStatusTest {

    private static final Set<String> ALLOWED = Set.of(
            "NEW->CONTACTED", "NEW->DISQUALIFIED",
            "CONTACTED->QUALIFIED", "CONTACTED->DISQUALIFIED");

    static Stream<Arguments> allPairs() {
        return Stream.of(LeadStatus.values())
                .flatMap(from -> Stream.of(LeadStatus.values()).map(to -> Arguments.of(from, to)));
    }

    @ParameterizedTest(name = "{0} -> {1}")
    @MethodSource("allPairs")
    void onlyTheDocumentedChangesAreAllowed(LeadStatus from, LeadStatus to) {
        boolean expected = ALLOWED.contains(from + "->" + to);
        assertThat(from.canChangeTo(to)).isEqualTo(expected);
    }

    @ParameterizedTest
    @MethodSource("finalStatuses")
    void finalStatusesAllowNothing(LeadStatus status) {
        for (LeadStatus target : LeadStatus.values()) {
            assertThat(status.canChangeTo(target)).isFalse();
        }
    }

    static Stream<LeadStatus> finalStatuses() {
        return Stream.of(QUALIFIED, DISQUALIFIED);
    }

    @ParameterizedTest
    @MethodSource("nonFinalStatuses")
    void changingToTheSameStatusIsRejected(LeadStatus status) {
        assertThat(status.canChangeTo(status)).isFalse();
    }

    static Stream<LeadStatus> nonFinalStatuses() {
        return Stream.of(NEW, CONTACTED);
    }
}
