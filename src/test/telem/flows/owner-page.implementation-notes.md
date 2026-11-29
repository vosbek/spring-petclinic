# Implementation notes: the owner page

Based on the Telem methodology (https://github.com/omervk/telem), adapted from telem-seed at commit `4995a9d` (https://github.com/forter/telem-seed, CC BY 4.0 for prose, MIT for code).

Change: `.foundry/changes/CHG-0002/intent.yaml`. Ticket: `.foundry/changes/CHG-0002/sources/ticket.md`. Feature: `src/test/resources/telem/features/owner-page.feature`. Analysis: `owner-page.analysis.md`.

## What the flow specifies

| Acceptance | Scenarios |
|---|---|
| AC-01 Leo, 16 years, the read of the owner claimed | "A person opens the page of an owner whose old cat is sixteen" (owner table, pet list, Leo's dt/dd list, no visits, both reads) |
| AC-02 born 2026-03-15, 8 months | "A pet born in March is shown as eight months old"; also "Several pets are listed in name order, each with its own age" |
| AC-03 born 2010-11-29, 15 years | "A pet whose birthday is tomorrow is shown one year younger"; the other side: "A pet whose birthday is today is shown at its new age" |
| AC-04 1 year, 1 month, 0 months | "A pet that is one year old today is shown as 1 year", "A pet that is one month old today is shown as 1 month", "A pet born this month is shown as 0 months"; the days before: "A pet whose first birthday is tomorrow is shown in months", "A pet one day short of one month is shown as 0 months"; and "A pet born today is shown as 0 months" |
| AC-05 no birth date, birth date after the day | "A pet with no birth date and a pet born tomorrow have empty Age lines" (a third pet with an age shows the rest of the page) |
| AC-06 every bundle | Outline "A person reading in <lang> sees the labels and both ages in that language", one row per `?lang=` code; `en` falls back to the base bundle. Plural forms: outline "In <lang>, a pet born <born> is shown as <shown>", one row per choice a bundle makes |
| AC-07 the suite can fail | `TelemSelfChecksTest` (four self-checks), `TelemCleanupIsolationTest` |
| Errors | "A person opens the page of an owner the store does not hold", "A person opens the page while the owner store is failing", "A person opens an owner page whose ID is not a number" |
| Edges beyond the ACs | leap day: "On 28 February of the next year the leap-day pet is shown in months", "On 1 March of the next year the leap-day pet is shown as 1 year"; "An owner with no pets is shown with an empty pet list" |

## Decision table

No tool checks this table at this rung.

| Birth date against the day | en (no `lang`) | each `?lang=` bundle |
|---|---|---|
| unknown | covered: "A pet with no birth date and a pet born tomorrow have empty Age lines" | belt: the empty branch is in the template, before any message is looked up |
| after the day | covered: same scenario | belt: as above |
| the day itself | covered: "A pet born today is shown as 0 months" | covered for the 0-month form of each choosing bundle: plural outline rows `2026-11-01` (same month form as born today) |
| under one month | covered: "A pet born this month is shown as 0 months" | covered: plural outline, `0 ...` rows for en, de, es, pt, hi, ru |
| one month exactly / day before | covered: "... one month old today ...", "... one day short of one month ..." | covered: plural outline, `1 ...` month rows |
| 2 to 11 months | covered: "A pet born in March ...", "A pet whose first birthday is tomorrow ..." | covered: language outline (8 months, every bundle), plural outline `2 ...` rows, ru `5 месяцев` |
| one year exactly / day before | covered: "... one year old today ...", "... first birthday is tomorrow ..." | covered: plural outline, `1 year` rows |
| many years, birthday today / tomorrow | covered: "... birthday is today ...", "... birthday is tomorrow ..." | covered: language outline (16 years, every bundle), plural outline year rows |
| 29 February, common year | covered: both leap-day scenarios | belt: `Pet.getAge` does not depend on the language |
| owner not found / store fails / ID not a number | covered: the three error scenarios | cannot-occur as a language cell: each fails before the template renders |

| Pets | Covered |
|---|---|
| none | "An owner with no pets is shown with an empty pet list" |
| one | the happy path and most scenarios |
| several, out of name order | "Several pets are listed in name order, each with its own age"; AC-05 scenario |

## Coverage loop

JaCoCo over `TelemSuiteTest` alone. In the classes the flow loads:

- `OwnerController.findOwner`, the `ownerId == null` branch: unreachable from `GET /owners/{ownerId}`; the path always holds an ID. It serves `/owners/new`, another flow.
- `OwnerController.showOwner`, its own not-found lambda: unreachable while the store answers both reads the same; `findOwner` fails first. It could only run if the owner were deleted between the two reads. Not specified.
- `Pet.getAge`, the `day == null` branch: unreachable from the page; `LocalDate.now(clock)` is never null.
- Every other uncovered line of `OwnerController`, `Owner`, `Pet` and `Visit` belongs to other flows (forms, search, visits).

## Not covered, and why

- **Visits.** Pets have no visits in any scenario. `Visit.isUpcoming()` and the `Visit()` constructor read the system clock with `LocalDate.now()`, which this change does not fake, so a scenario with visits would depend on the real day. The visits table and its Edit and Cancel links are not specified; "no visits are shown for any pet" pins only that none are shown. Recorded as an unknown in the codebase map.
- **The error page.** MockMvc does not run the servlet container's error dispatch, so for a missing owner or a failing store the scenarios specify the exception the controller throws, not Spring Boot's HTTP 500 error page.
- **Edit Owner, Add New Pet, Edit Pet, Add Visit links, the layout and the navigation.** Not claimed; they are not part of the age and they do not change with the day.
- **A language with no bundle.** It falls back to the JVM's default locale (`spring.messages.fallback-to-system-locale` is `true` by default), so it depends on the machine. Not specified.
- **The blind test (backfill step 10) was not run.** It needs a fresh subagent that reads only the feature file, and this session has no subagents. A reviewer can run it later.

## Deviations from the brief, for the reviewer

- **JUnit 6.1.3 instead of the Boot BOM's 6.0.3.** Cucumber 8.0.4's engine needs a JUnit 6.1 class for parallel execution; with 6.0.3 the suite fails with `NoClassDefFoundError`. Both builds set `junit-jupiter.version` to 6.1.3, test scope only, so `junit-platform-suite` comes from the Boot BOM with that property overridden.
- **`@WebMvcTest` with a filter, not `@WebMvcTest(OwnerController.class)`.** `OwnerController` is package-private, so the `telem` package cannot name it. `OtherControllersFilter` excludes every other controller, which gives the same slice.
- **The Gradle build was not run.** It needs a Java 17 toolchain, this machine has only JDK 21, and the build has no toolchain download repositories. The Gradle dependencies mirror the Maven ones; they are not verified here.

## Production findings, characterised and not fixed

- **Russian years from 36 on.** `messages_ru.properties` `ageYears` stops choosing at 35, so 41 is shown as "41 лет"; Russian says "41 год" (and "42 года"). The plural outline row `1985-11-28 | 41 лет` pins today's behaviour. A fix belongs to a later change to the bundle.
- **Farsi digits.** `?lang=fa` shows the age in Persian digits ("۱۶ سال") and the birth date in ASCII digits ("2010-09-07"). It may be intended; it is reported, not judged.
- **Two reads per page.** `GET /owners/{ownerId}` reads the owner twice (`findOwner` and `showOwner`). Not a bug in output; one read is redundant.

## Fakes

- `FakeOwnerRepository`: `findById` only, parity written (`TelemOwnerRepositoryParityTest`: found with pets and visits, not found, null ID). Not provisional.
- `FakeClock`: answers the day the scenario sets; it stands for no stored behaviour, so it has no parity test.

## Mutation

The Foundry probe (`tools/mutation-probe.mjs`) plants mutants in a clean copy of a commit; this work is not committed, and the bundles are outside the change's map. So the same procedure was run on a copy of the working tree outside the repository: a control run with nothing planted, then each mutant planted alone, then both suites run. `telem` is `TelemSuiteTest`; `old` is `PetAgeTests`, `OwnerControllerTests` and `I18nPropertiesSyncTest`. Both passed the control run. Every mutant compiled.

| Mutant | What | telem | old |
|---|---|---|---|
| T1 | template: age on the day after today | killed | survived |
| T2 | template: years only from 2 | killed | survived |
| T3 | template: years use the month message | killed | survived |
| T4 | template: no age shows a dash | killed | survived |
| T5 | template: today from `#temporals.createToday()` again | killed | survived |
| T6 | template: Age label uses the Type message | killed | survived |
| B1 | base bundle: "1 years" | killed | survived |
| B2 | de: "1 Monate" | killed | survived |
| B3 | ru: "21 лет" | killed | survived |
| B4 | fa: year word changed | killed | survived |
| B5 | ja: Age label changed | killed | survived |
| B6 | tr: month word changed | killed | survived |
| B7 | hi: one month uses the plural | killed | survived |
| B8 | ko: month word changed | killed | survived |
| J1 | `Pet.getAge`: a pet born today has no age | killed | survived |
| J2 | `Pet.getAge`: years only from 2 | killed | survived |
| J3 | `Pet.getAge`: months rounded up | killed | killed |
| J4 | `OwnerController`: today from `LocalDate.now()` | killed | survived |
| J5 | `OwnerController`: always the system clock | killed | survived |
| J6 | `OwnerController`: not-found message changed | killed | survived |
| J7 | `OwnerController`: a third read of the owner | killed | survived |

Killed by the Telem suite: 21 of 21. Killed only by the Telem suite: 20. Survived both: none. T5, J4 and J5 survive any scenario set on the machine's own date; the leap-day scenarios, on 2025, kill them.

PIT was not run. These hand-planted Java mutants cover `Pet.getAge` and the flow's code in `OwnerController`; a PIT run over the Cucumber suite on the JUnit Platform is left for a later flow.
