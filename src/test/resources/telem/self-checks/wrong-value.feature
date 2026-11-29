# Self-check: a wrong expected value fails the scenario.
# Leo, born 2010-09-07, is 16 on 2026-11-28. This scenario expects 17 years.
# It must fail. TelemSelfChecksTest requires that, with the reason named there.
# Intent: .foundry/changes/CHG-0002/intent.yaml (REQ-03, AC-07)
Feature: Self-check, a wrong expected value

  Scenario: A scenario that expects the wrong age fails
    Given the day is 2026-11-28
    And the person has not chosen a language, so the page is in English
    And the owner store holds owner 1, George Franklin
    And owner 1 has the cat Leo, born 2010-09-07
    And the owner page's reads of owner 1 are claimed by the default "owner-page-reads"
    When a person opens the owner page of owner 1
    Then the pet Leo is shown as:
      | Name       | Leo        |
      | Birth Date | 2010-09-07 |
      | Age        | 17 years   |
      | Type       | cat        |
