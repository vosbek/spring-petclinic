# CHG-0005: name the owner in CODEOWNERS for the files that decide how changes are checked

The owner's words, relayed by the coordinator on 2026-11-29, in reply to a list of items that each carried a recommendation: "thats been approved. accept all recommendations" (FBK-M1-07 in Foundry's `feedback/M1/2026-11-28-owner.md`).

One of the accepted items is D-M2-2: a `CODEOWNERS` file naming the owner for the Foundry job and the files it reads, with required code-owner review in the ruleset, in place of switching the ruleset off to change them.

Foundry's `spec/bootstrap.md` lists the protected files, and says: "CODEOWNERS names the owner for every file in the table, itself included."

| Path | What it controls |
|---|---|
| `/.github/workflows/` | The required job `foundry chain verify` and its pin, and how Pet Clinic is tested and released |
| `/.github/CODEOWNERS` | Who must review a change to the files in this table |
| `/.foundry/roles.yaml` | Who may decide on which record |
| `/.telem/scope.yaml` | Which paths need a Telem run that passed |

The owner is `@vosbek`.

The file does nothing alone. It takes effect when the owner ticks "Require review from Code Owners" in the ruleset on `main` (Step B in Foundry's `status/M2-owner-steps.md`), and that step comes after this change is merged.
