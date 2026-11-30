# CHG-0007: move the Foundry pin of the required job to 2772019, which carries the redaction rules

The owner's words, relayed by the coordinator on 2026-11-29 (FBK-M2-11 in Foundry's feedback), on ADR-008 in `vosbek/foundry`: "A is fine". Option A is the redaction change and its rules, with the owner's GO on a redaction anchored on the owner being the only code owner of `.foundry/redactions/`.

ADR-008, Consequences: "The fork needs, through `spec/bootstrap.md`: the CODEOWNERS line, and the Foundry pin moved to a commit with these rules. Both are protected-file changes that need the owner's review."

The coordinating builder named the commit on 2026-11-30: Foundry `2772019e826aacc98dda4d0c8c7a7f05e238030f`, pushed to `vosbek/foundry` main. It contains `bbe37c0`, which brought the redaction rules (`redaction.target`, `redaction.digest`, `redaction.lines`, `redaction.go`), and the M2 runner and UI work.

Foundry's `spec/bootstrap.md`, "Moving the Foundry pin": the change's only file outside `.foundry/` is `foundry.yml`; its evidence has a layer named pin parity, `foundry chain verify --require all` at the old and the new pin against the last merged change at its own head and base (both exit 0) and against a known-bad pull request (both exit 1, on the same rule), with any difference explained finding by finding.
