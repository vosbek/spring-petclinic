# Self-check: an outbound network call fails with the network block's own message.
# The step opens a connection the way an HTTP client in the application would.
# It must fail. TelemSelfChecksTest requires that, with the reason named there.
# Intent: .foundry/changes/CHG-0002/intent.yaml (REQ-03, AC-07)
Feature: Self-check, an outbound network call

  Scenario: A scenario whose code reaches the network fails
    Given the day is 2026-11-28
    When the code under test connects to "https://example.invalid/telem-self-check"
