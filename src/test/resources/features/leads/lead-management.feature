Feature: Lead management
  As a sales rep
  I want to record and qualify leads
  So that I know which potential customers are worth pursuing

  Background:
    Given the CRM has no leads

  Scenario: Create a valid lead
    When a sales rep creates a lead with name "Ana Popescu", email "ana@acme.com" and company "Acme"
    Then the lead is created
    And the lead has status "NEW"

  Scenario: Company is optional
    When a sales rep creates a lead with name "Ana Popescu" and email "ana@acme.com"
    Then the lead is created

  Scenario: Reject a lead without a name
    When a sales rep creates a lead with name "" and email "ana@acme.com"
    Then the lead is rejected because "fullName" is invalid

  Scenario: Reject a lead whose name is only spaces
    When a sales rep creates a lead with name "   " and email "ana@acme.com"
    Then the lead is rejected because "fullName" is invalid
    And no lead is saved

  Scenario Outline: Reject a lead with an invalid email
    When a sales rep creates a lead with name "Ana Popescu" and email "<email>"
    Then the lead is rejected because "email" is invalid

    Examples:
      | email         |
      |               |
      | not-an-email  |
      | ana@          |

  # The quotes sit in the cells, not in the step: Cucumber trims table cells,
  # so an unquoted " ana@acme.com" would silently lose its space.
  Scenario Outline: Reject an email with leading or trailing spaces
    When a sales rep creates a lead with name "Ana Popescu" and email <email>
    Then the lead is rejected because "email" is invalid
    And no lead is saved

    Examples:
      | email              |
      | " ana@acme.com"    |
      | "ana@acme.com "    |
      | "  ana@acme.com  " |

  Scenario: Reject a duplicate email regardless of letter case
    Given a lead exists with email "ana@acme.com"
    When a sales rep creates a lead with name "Ana P." and email "ANA@Acme.com"
    Then the lead is rejected as a duplicate
    And there is exactly 1 lead with email "ana@acme.com"

  Scenario: View a lead
    Given a lead exists with email "ana@acme.com"
    When a sales rep views that lead
    Then they see the lead with email "ana@acme.com" and status "NEW"

  Scenario: View a lead that does not exist
    When a sales rep views a lead that does not exist
    Then the lead is not found

  Scenario: List all leads
    Given a lead exists with email "a@acme.com" and status "NEW"
    And a lead exists with email "b@acme.com" and status "QUALIFIED"
    When a sales rep lists all leads
    Then they see the leads with emails "a@acme.com" and "b@acme.com"

  Scenario: List leads filtered by status
    Given a lead exists with email "new@acme.com" and status "NEW"
    And a lead exists with email "contacted@acme.com" and status "CONTACTED"
    When a sales rep lists leads with status "CONTACTED"
    Then they see only the lead with email "contacted@acme.com"

  Scenario Outline: Allowed status change
    Given a lead exists with status "<from>"
    When a sales rep changes the lead status to "<to>"
    Then the lead has status "<to>"

    Examples:
      | from      | to           |
      | NEW       | CONTACTED    |
      | CONTACTED | QUALIFIED    |
      | NEW       | DISQUALIFIED |
      | CONTACTED | DISQUALIFIED |

  Scenario Outline: Forbidden status change
    Given a lead exists with status "<from>"
    When a sales rep changes the lead status to "<to>"
    Then the status change is rejected
    And the lead has status "<from>"

    Examples:
      | from         | to           |
      | NEW          | QUALIFIED    |
      | NEW          | NEW          |
      | CONTACTED    | NEW          |
      | QUALIFIED    | CONTACTED    |
      | QUALIFIED    | DISQUALIFIED |
      | DISQUALIFIED | NEW          |

  Scenario: Reject an unknown status
    Given a lead exists with status "NEW"
    When a sales rep changes the lead status to "FOO"
    Then the lead is rejected because "status" is invalid
    And the lead has status "NEW"
