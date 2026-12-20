package com.example.crm.bdd;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import com.jayway.jsonpath.JsonPath;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.RequestBuilder;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import tools.jackson.databind.json.JsonMapper;

/**
 * Glue between lead-management.feature and the REST API.
 * Every lead is created through the API (never inserted directly), so the
 * scenarios exercise the same paths a real client would.
 */
public class LeadSteps {

    private static final String LEADS = "/api/leads";
    private static final long MISSING_ID = Long.MAX_VALUE;
    private static final AtomicInteger EMAIL_SEQ = new AtomicInteger();

    /** Allowed path from NEW to each status, used to arrange a lead in that status via the API. */
    private static final Map<String, List<String>> PATH_FROM_NEW = Map.of(
            "NEW", List.of(),
            "CONTACTED", List.of("CONTACTED"),
            "QUALIFIED", List.of("CONTACTED", "QUALIFIED"),
            "DISQUALIFIED", List.of("DISQUALIFIED"));

    @Autowired private MockMvc mvc;
    @Autowired private JsonMapper json;
    @Autowired private JdbcTemplate jdbc;

    // Scenario state: Cucumber creates a fresh LeadSteps object per scenario.
    private MockHttpServletResponse response;
    private Long currentLeadId;

    // ---------- Given ----------

    @Given("the CRM has no leads")
    public void theCrmHasNoLeads() {
        // The table only exists once the Lead entity is mapped; before that there is nothing to clear.
        Integer tables = jdbc.queryForObject(
                "SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES WHERE UPPER(TABLE_NAME) = 'LEADS'", Integer.class);
        if (tables != null && tables > 0) {
            jdbc.update("DELETE FROM leads");
        }
    }

    @Given("a lead exists with email {string}")
    public void aLeadExistsWithEmail(String email) throws Exception {
        aLeadExistsWithEmailAndStatus(email, "NEW");
    }

    @Given("a lead exists with status {string}")
    public void aLeadExistsWithStatus(String status) throws Exception {
        aLeadExistsWithEmailAndStatus(uniqueEmail(), status);
    }

    @Given("a lead exists with email {string} and status {string}")
    public void aLeadExistsWithEmailAndStatus(String email, String status) throws Exception {
        MockHttpServletResponse created = send(post(LEADS), body("Test Lead", email, null));
        assertThat(created.getStatus()).as("precondition: create lead " + email).isEqualTo(201);
        currentLeadId = idOf(created);

        for (String next : PATH_FROM_NEW.get(status)) {
            MockHttpServletResponse changed = send(patch(LEADS + "/" + currentLeadId + "/status"), Map.of("status", next));
            assertThat(changed.getStatus()).as("precondition: move lead to " + next).isEqualTo(200);
        }
    }

    // ---------- When ----------

    @When("a sales rep creates a lead with name {string}, email {string} and company {string}")
    public void createsLeadWithCompany(String name, String email, String company) throws Exception {
        create(name, email, company);
    }

    @When("a sales rep creates a lead with name {string} and email {string}")
    public void createsLead(String name, String email) throws Exception {
        create(name, email, null);
    }

    @When("a sales rep views that lead")
    public void viewsThatLead() throws Exception {
        response = send(get(LEADS + "/" + currentLeadId), null);
    }

    @When("a sales rep views a lead that does not exist")
    public void viewsMissingLead() throws Exception {
        response = send(get(LEADS + "/" + MISSING_ID), null);
    }

    @When("a sales rep lists leads with status {string}")
    public void listsLeadsWithStatus(String status) throws Exception {
        response = send(get(LEADS).param("status", status), null);
    }

    @When("a sales rep lists all leads")
    public void listsAllLeads() throws Exception {
        response = send(get(LEADS), null);
    }

    @When("a sales rep changes the lead status to {string}")
    public void changesStatus(String status) throws Exception {
        response = send(patch(LEADS + "/" + currentLeadId + "/status"), Map.of("status", status));
    }

    // ---------- Then ----------

    @Then("the lead is created")
    public void theLeadIsCreated() {
        assertThat(response.getStatus()).isEqualTo(201);
    }

    @Then("the lead has status {string}")
    public void theLeadHasStatus(String status) throws Exception {
        // Re-read the lead so we check what was persisted, not just what the last response claimed.
        MockHttpServletResponse current = send(get(LEADS + "/" + currentLeadId), null);
        assertThat(current.getStatus()).isEqualTo(200);
        assertThat(read(current, "$.status")).isEqualTo(status);
    }

    @Then("the lead is rejected because {string} is invalid")
    public void rejectedBecauseFieldInvalid(String field) throws Exception {
        assertThat(response.getStatus()).isEqualTo(400);
        assertThat(response.getContentAsString())
                .as("400 body must be our Problem Details with fieldErrors, not Spring's empty default")
                .isNotEmpty();
        Map<String, Object> fieldErrors = JsonPath.read(response.getContentAsString(), "$.fieldErrors");
        assertThat(fieldErrors).containsKey(field);
    }

    @Then("the lead is rejected as a duplicate")
    public void rejectedAsDuplicate() throws Exception {
        assertThat(response.getStatus()).isEqualTo(409);
        // Both a duplicate and a forbidden status change answer 409: the title tells them apart.
        assertThat(read(response, "$.title")).isEqualTo("Duplicate lead");
    }

    @Then("there is exactly {int} lead with email {string}")
    public void exactlyLeadsWithEmail(int count, String email) throws Exception {
        MockHttpServletResponse all = send(get(LEADS), null);
        assertThat(all.getStatus()).isEqualTo(200);
        List<String> emails = JsonPath.read(all.getContentAsString(), "$[*].email");
        assertThat(emails).filteredOn(e -> e.equalsIgnoreCase(email)).hasSize(count);
    }

    /**
     * Not "the CRM has no leads": that Given clears the table, so as a Then it would always pass.
     * The Background starts every scenario empty, so an empty list means the rejected request saved nothing.
     */
    @Then("no lead is saved")
    public void noLeadIsSaved() throws Exception {
        MockHttpServletResponse all = send(get(LEADS), null);
        assertThat(all.getStatus()).isEqualTo(200);
        List<String> emails = JsonPath.read(all.getContentAsString(), "$[*].email");
        assertThat(emails).as("a rejected request must not save a lead").isEmpty();
    }

    @Then("they see the leads with emails {string} and {string}")
    public void theySeeLeads(String first, String second) throws Exception {
        assertThat(response.getStatus()).isEqualTo(200);
        List<String> emails = JsonPath.read(response.getContentAsString(), "$[*].email");
        assertThat(emails).containsExactlyInAnyOrder(first, second);
    }

    @Then("they see the lead with email {string} and status {string}")
    public void theySeeLead(String email, String status) throws Exception {
        assertThat(response.getStatus()).isEqualTo(200);
        assertThat(read(response, "$.email")).isEqualTo(email);
        assertThat(read(response, "$.status")).isEqualTo(status);
    }

    @Then("the lead is not found")
    public void theLeadIsNotFound() throws Exception {
        assertThat(response.getStatus()).isEqualTo(404);
        // A bare 404 also happens when the endpoint itself is missing; the title proves our API answered.
        assertThat(response.getContentAsString())
                .as("404 body must be our Problem Details, not an empty 'no such endpoint' response")
                .isNotEmpty();
        assertThat(read(response, "$.title")).isEqualTo("Lead not found");
    }

    @Then("they see only the lead with email {string}")
    public void theySeeOnlyLead(String email) throws Exception {
        assertThat(response.getStatus()).isEqualTo(200);
        List<String> emails = JsonPath.read(response.getContentAsString(), "$[*].email");
        assertThat(emails).containsExactly(email);
    }

    @Then("the status change is rejected")
    public void statusChangeRejected() throws Exception {
        assertThat(response.getStatus()).isEqualTo(409);
        assertThat(read(response, "$.title")).isEqualTo("Status change not allowed");
    }

    // ---------- helpers ----------

    private void create(String name, String email, String company) throws Exception {
        response = send(post(LEADS), body(name, email, company));
        if (response.getStatus() == 201) {
            currentLeadId = idOf(response);
        }
    }

    private static Map<String, Object> body(String name, String email, String company) {
        Map<String, Object> body = new HashMap<>();
        body.put("fullName", name);
        body.put("email", email);
        if (company != null) {
            body.put("company", company);
        }
        return body;
    }

    private MockHttpServletResponse send(
            MockHttpServletRequestBuilder request,
            Object jsonBody) throws Exception {
        RequestBuilder builder = jsonBody == null
                ? request.accept(MediaType.APPLICATION_JSON)
                : request.accept(MediaType.APPLICATION_JSON)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json.writeValueAsString(jsonBody));
        return mvc.perform(builder).andReturn().getResponse();
    }

    private static Long idOf(MockHttpServletResponse response) throws Exception {
        Number id = JsonPath.read(response.getContentAsString(), "$.id");
        return id.longValue();
    }

    private static String read(MockHttpServletResponse response, String path) throws Exception {
        return JsonPath.read(response.getContentAsString(), path);
    }

    private static String uniqueEmail() {
        return "lead-" + EMAIL_SEQ.incrementAndGet() + "@example.com";
    }
}
