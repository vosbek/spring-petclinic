# Self-check: an output left unclaimed fails the scenario, naming the datum.
# This scenario opens the owner page but never claims the two reads of the owner, and
# declares no default for them. The @After hook's unowned check must fail it.
# It must fail. TelemSelfChecksTest requires that, with the reason named there.
# Intent: .foundry/changes/CHG-0002/intent.yaml (REQ-03, AC-07)
Feature: Self-check, an unclaimed read

  Scenario: A scenario that leaves the reads of the owner unclaimed fails
    Given the day is 2026-11-28
    And the person has not chosen a language, so the page is in English
    And the owner store holds owner 1, George Franklin
    And owner 1 has the cat Leo, born 2010-09-07
    When a person opens the owner page of owner 1
    Then the pet Leo is shown as:
      | Name       | Leo        |
      | Birth Date | 2010-09-07 |
      | Age        | 16 years   |
      | Type       | cat        |
