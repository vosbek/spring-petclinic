# Self-check: a scenario that sets no day fails, naming the missing Given.
# The owner page reads today's date from the clock; this scenario never sets it.
# It must fail. TelemSelfChecksTest requires that, with the reason named there.
# Intent: .foundry/changes/CHG-0002/intent.yaml (REQ-03, AC-07)
Feature: Self-check, no day set

  Scenario: A scenario that does not set the day fails
    Given the person has not chosen a language, so the page is in English
    And the owner store holds owner 1, George Franklin
    And owner 1 has the cat Leo, born 2010-09-07
    And the owner page's reads of owner 1 are claimed by the default "owner-page-reads"
    When a person opens the owner page of owner 1
    Then the pet Leo is shown as:
      | Name       | Leo        |
      | Birth Date | 2010-09-07 |
      | Age        | 16 years   |
      | Type       | cat        |
