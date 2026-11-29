# Writing Telem scenarios in spring-petclinic

Based on the Telem methodology (https://github.com/omervk/telem), adapted from telem-seed at commit `4995a9d` (https://github.com/forter/telem-seed, CC BY 4.0 for prose, MIT for code). The rules are in Foundry's pack skill `telem-method`; this page is how they apply here.

## Where things are

- Flows: `src/test/resources/telem/features/<flow>.feature`. Self-checks: `src/test/resources/telem/self-checks/`, never in the main run.
- Glue: `src/test/java/org/springframework/samples/petclinic/telem/` — `support/` (World, hooks, network block, Spring wiring), `steps/`, `fakes/`, `selfchecks/` (steps only the self-checks use).
- Run: `./mvnw -B test -Dtest='*Telem*' -Dsurefire.failIfNoSpecifiedTests=false`. The whole build: `./mvnw -B verify`.

## A scenario

- Background, Given, one When, Then. Thens in this order: what the page shows, then the reads (`the owner store was read for owner 1 ...`), then outputs, then absences.
- The day is always a Given: `Given the day is 2026-11-28`. The clock reads noon of that day in UTC. Without it the page fails, naming the missing Given.
- The language is always a Given: `Given the person reads the page in the language "de"` or `Given the person has not chosen a language, so the page is in English`.
- A Given of a pet or a day may end with a reason after a comma: `owner 1 has the cat Tom, born 2010-11-29, the day after the day of the scenario`. The reason is for the reader; the step ignores it.
- Every value a Then checks is written in the scenario. Never work an age out in a step.
- Assert the whole dt/dd list of a pet with `Then the pet <name> is shown as:` and a two-column table, in page order. An empty cell is an empty `dd`.
- `Then the page lists the pets, in this order: Basil, Leo` owns the list of pets. Use it when a scenario has more than one pet.

## Reads and the named default

The owner page reads the owner twice: `OwnerController.findOwner` (the `@ModelAttribute`) and `showOwner` each call `findById`. The happy path claims both reads itself. Every other scenario that opens a found owner declares the default:

```gherkin
And the owner page's reads of owner 1 are claimed by the default "owner-page-reads"
```

The `@After` hook claims a declared default before the unowned check. A scenario about a missing owner or a failing store does not declare it, and claims its one read with its own Then.

## When a step already failed

The `@After` hook then only cleans up, so the step's failure is the one reported, not a list of reads it never got to claim.

## Languages

Every bundle under `src/main/resources/messages/` has one Examples row in the language outline, and every plural choice a bundle makes has a row in the plural outline. Read the words from the bundle, and write what the page shows: Farsi shows Persian digits (`۱۶ سال`), because `MessageFormat` formats `{0}` for the locale. A new bundle needs its rows in both outlines.

## Lessons from the first flow

- A Then that only checks a status code or a substring is not a Then here; parse with jsoup and compare the whole list.
- Pets are shown in name order because `Owner.pets` is `@OrderBy("name")`. The fake sorts the same way, and its parity test checks it.
