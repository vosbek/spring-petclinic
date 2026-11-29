# Flow analysis: the owner page

Based on the Telem methodology (https://github.com/omervk/telem), adapted from telem-seed at commit `4995a9d` (https://github.com/forter/telem-seed, CC BY 4.0 for prose, MIT for code).

Change: `.foundry/changes/CHG-0002/intent.yaml` (REQ-01, REQ-02, REQ-03). Feature: `src/test/resources/telem/features/owner-page.feature`.

## Handler

`GET /owners/{ownerId}`, `owner.OwnerController`:

1. `@InitBinder setAllowedFields`: disallows `id` binding. No output.
2. `@ModelAttribute("owner") findOwner(Integer ownerId)`: `owners.findById(ownerId)`, or `IllegalArgumentException("Owner not found with id: <id>. Please ensure the ID is correct and the owner exists in the database.")`. A path that is not a number fails conversion first: `MethodArgumentTypeMismatchException`, HTTP 400, no read.
3. `showOwner(int ownerId)`: `owners.findById(ownerId)` again, or `IllegalArgumentException("Owner not found with id: <id>. Please ensure the ID is correct ")`; then the model gets `owner` and `today` (`LocalDate.now(clock)`), view `owners/ownerDetails`.
4. `owners/ownerDetails.html` inside `fragments/layout.html`: the owner table (Name, Address, City, Telephone), Edit Owner and Add New Pet links, then per pet a `dl` (Name, Birth Date `yyyy-MM-dd`, Age, Type) and a visits table (visit date, description, Edit and Cancel links when `visit.upcoming`, then Edit Pet and Add Visit links).
5. Age line: `pet.getAge(today)`; empty when null, else `ageYears(years)` when years > 0, else `ageMonths(months)`.

`Pet.getAge(day)`: null when the birth date is null, the day is null, or the birth date is after the day; else `Period.between`, reduced to whole years, or whole months under one year.

## IO dependencies

| Dependency | Kind | Fake |
|---|---|---|
| `OwnerRepository.findById`, twice per found owner | read | `FakeOwnerRepository` |
| `Clock` (today) | input | `FakeClock` |
| `LocalDate.now()` in `Visit()` and `Visit.isUpcoming()` | input, system clock | not faked; scenarios have no visits |
| Templates, message bundles | the application | real |

No writes. No outbound HTTP.

## Dimensions

- Day against birth date: unknown, after the day, the day itself, under one month, one month exactly and the day before, under one year, one year exactly and the day before, many years on the birthday and the day before, 29 February in a common year.
- Language: the eleven bundles; `?lang=` for de, en (falling back to the base bundle), es, fa, hi, ja, ko, pt, ru, tr; no `lang` gives English.
- Plural choices: base (en), de, es, pt choose by 0/1/many for months and 1/many for years; hi chooses for months only; ru has choices at 0, 1, 2, 5 for months and 1, 2, 5, 21, 22, 25, 31, 32, 35 for years; fa, ja, ko, tr have one form.
- Owner: found, not found, store fails, ID not a number.
- Pets: none, one, several (name order).
- Visits: none. Visits with dates are a non-goal (map unknown).

## Missing fakes

None for this flow. `PetTypeRepository` and `VetRepository` are not reached.
