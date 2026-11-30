# CHG-0006: give `.foundry/redactions/` to the owner in CODEOWNERS

The owner's words, relayed by the coordinator on 2026-11-29 (FBK-M2-11 in Foundry's feedback), on ADR-008 in `vosbek/foundry`: "A is fine". Option A is the redaction change and its rules, with the owner's GO on a redaction anchored on the owner being the only code owner of `.foundry/redactions/`.

ADR-008 says: "`redaction.go` reads `.github/CODEOWNERS` on the base, finds the owners GitHub asks for `.foundry/redactions/<CHG-nnnn>.yaml`, and requires exactly one GitHub user there. The GO's `by` must be that login. The line the fork needs is `/.foundry/redactions/ @<owner's login>`."

Foundry's fork procedure for the redaction (`evidence/M2/redaction/README.md`, step 1): a five-record change, as CHG-0005 was, whose only file outside `.foundry/` is `.github/CODEOWNERS`. It adds `/.foundry/redactions/ @vosbek` as the last line: a later wildcard line naming other owners would void it.

The owner is `@vosbek`. The redaction itself (CHG-0002's build record, cleaned at the tip only) is a later change, after this one and the Foundry pin move are on `main`.
