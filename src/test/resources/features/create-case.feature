# Candidate task: write one business-readable scenario here.
# This is a design artefact, not a wired Cucumber runner.
# Java tests in this track run through Serenity's JUnit integration.
Feature: A newly created case becomes available
  Scenario: An authenticated user retrieves a newly created case
    Given I am authenticated as a user allowed to create cases
    When I create a case with reference "TEST-123"
    Then the case is accepted with a new identifier
    And within three seconds the case is available with that identifier and reference
