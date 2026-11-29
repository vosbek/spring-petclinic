# Telem bootstrap report: spring-petclinic

Based on the Telem methodology (https://github.com/omervk/telem), adapted from telem-seed at commit `4995a9d` (https://github.com/forter/telem-seed, CC BY 4.0 for prose, MIT for code), through Foundry's pack skills `telem-method` and `telem-backfill` (plugin version 0.1.0).

Change: `.foundry/changes/CHG-0002/intent.yaml`. Ticket: `.foundry/changes/CHG-0002/sources/ticket.md`.

## Entry points

Spring MVC controllers, rendered with Thymeleaf from `src/main/resources/templates/`:

| Controller | Paths | Telem flows |
|---|---|---|
| `owner.OwnerController` | `/owners/new`, `/owners/find`, `/owners`, `/owners/{ownerId}`, `/owners/{ownerId}/edit` | `GET /owners/{ownerId}` (owner page) |
| `owner.PetController` | `/owners/{ownerId}/pets/new`, `/owners/{ownerId}/pets/{petId}/edit` | none |
| `owner.VisitController` | `/owners/{ownerId}/pets/{petId}/visits/new` | none |
| `owner.VisitChangeController` | `/owners/{ownerId}/pets/{petId}/visits/{visitId}/edit`, `/cancel` | none |
| `vet.VetController` | `/vets.html`, `/vets` | none |
| `system.WelcomeController`, `system.CrashController` | `/`, `/oups` | none |

## Outbound IO boundaries

| Boundary | Where | Faked by |
|---|---|---|
| `OwnerRepository` (Spring Data JPA) | `OwnerController`, `PetController`, `VisitController`, `VisitChangeController` | `telem.fakes.FakeOwnerRepository` (`findById` only) |
| `PetTypeRepository` | `PetController`, `PetTypeFormatter` | not yet, no flow reaches it |
| `VetRepository` (cached) | `VetController` | not yet |
| Clock: the owner page's "today" | `OwnerController`, through `ObjectProvider<Clock>` | `telem.fakes.FakeClock` |
| Clock: `Visit()` constructor and `Visit.isUpcoming()` call `LocalDate.now()` | `owner.Visit` | not faked; see the flow notes |
| Randomness | none found | |
| Outbound HTTP, mail, queues | none found | the network block refuses them anyway |

Metrics, tracing and logging (Actuator) are left as they are, never claimed.

## Feature flags

None. No `@ConditionalOnProperty` or flag client is in `src/main`.

## Configuration that changes output

- Locale: `system.WebConfiguration` uses a `SessionLocaleResolver` with English as the default and a `LocaleChangeInterceptor` on `?lang=`. A request with no `lang` and no session gets English, whatever `Accept-Language` says.
- Message bundles: `spring.messages.basename=messages/messages`, eleven files under `src/main/resources/messages/`. `messages_en.properties` is empty and falls back to `messages.properties`.
- `spring.messages.fallback-to-system-locale` is not set, so it is Spring Boot's default, `true`: a `lang` with no bundle (for example `fr`) falls back to the JVM's default locale's bundle, which differs by machine. No scenario uses such a language; see `COLLECTED-WISDOM.md`.
- `database` (`h2`, `mysql`, `postgres`) selects the schema and data scripts. The Telem flows do not reach a database.

## Bootstrap steps

| Step | Result |
|---|---|
| Dependencies | `pom.xml` and `build.gradle`, test scope: `io.cucumber:cucumber-bom` 8.0.4 imported, `cucumber-java`, `cucumber-spring`, `cucumber-junit-platform-engine`, `org.junit.platform:junit-platform-suite`, `org.jsoup:jsoup` 1.22.2. Cucumber 8.0.4's engine needs JUnit 6.1, so `junit-jupiter.version` is set to 6.1.3 in both builds (Spring Boot 4.1.0 manages 6.0.3). |
| Entry point | `OwnerController` takes an `ObjectProvider<Clock>` and puts `today` (`LocalDate.now(clock)`) in the owner page's model; `ownerDetails.html` uses `${today}` in place of `#temporals.createToday()`. With no `Clock` bean the clock is `Clock.systemDefaultZone()`, which is what `#temporals.createToday()` read, so the page shows the same thing (INV-01). |
| Suite class | `telem.TelemSuiteTest`: `@Suite`, `@IncludeEngines("cucumber")`, `@SelectClasspathResource("telem/features")`, glue `telem.support` and `telem.steps`, parallel on. |
| World | `telem.support.TelemWorld`: `@CucumberContextConfiguration`, `@WebMvcTest` with every controller except `OwnerController` excluded (see `COLLECTED-WISDOM.md` for why it is not `@WebMvcTest(OwnerController.class)`), `@Import(TelemFakesConfiguration.class)`, MockMvc. |
| Fakes | `FakeOwnerRepository` (parity: `telem.TelemOwnerRepositoryParityTest`), `FakeClock`. |
| Hooks | `telem.support.TelemHooks`: network block in `@BeforeAll`, scenario ID in `@Before`, one `@After`. |
| Self-checks | Four features under `src/test/resources/telem/self-checks/`, run by `telem.TelemSelfChecksTest`; cleanup isolation in `telem.TelemCleanupIsolationTest`. |
| Prove it | With no feature, the suite fails: JUnit 6's `@Suite` reports "did not discover any tests". That is stricter than "zero scenarios run green", and it stays, so an empty selection cannot pass. One smoke scenario then passed (9 steps, 2 hooks) and was deleted. |
