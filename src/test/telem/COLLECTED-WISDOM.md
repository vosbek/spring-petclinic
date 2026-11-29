# Collected wisdom: Telem in spring-petclinic

Based on the Telem methodology (https://github.com/omervk/telem), adapted from telem-seed at commit `4995a9d` (https://github.com/forter/telem-seed, CC BY 4.0 for prose, MIT for code).

Gotchas the code does not make obvious.

- **`OwnerController` is package-private.** `@WebMvcTest(OwnerController.class)` cannot name it from the `telem` package. `TelemWorld` uses `@WebMvcTest` with `telem.support.OtherControllersFilter`, which excludes every `@Controller` except `OwnerController`. The other default filters of `@WebMvcTest` (for example `WebConfiguration`, which sets the locale resolver) stay.
- **The owner page reads the owner twice**: once in `findOwner`, the `@ModelAttribute("owner")` method, and once in `showOwner`. A missing owner fails in `findOwner`, so `showOwner`'s own not-found message cannot be reached unless the owner disappears between the two reads.
- **Cucumber 8.0.4 needs JUnit 6.1.** Its engine loads `ParallelHierarchicalTestExecutorServiceFactory`, which JUnit 6.0 does not have; with Spring Boot 4.1.0's JUnit 6.0.3 the suite fails with `NoClassDefFoundError`. Both builds set `junit-jupiter.version` to 6.1.3.
- **JUnit 6's `@Suite` fails when it finds no tests.** A suite with no features is red, not green.
- **A deleted feature file still runs** from `target/test-classes` until the next `clean`. Run `./mvnw clean` after deleting or renaming a feature.
- **MockMvc does not render the error page.** An exception the controller does not handle comes out of `perform` as a `ServletException`; the World keeps it and a Then claims it. In the running app the same request gets Spring Boot's error page with HTTP 500. The scenarios specify the exception, not the error page.
- **Farsi numbers are Persian digits.** `MessageFormat` formats `{0}` with the locale's digits, so `?lang=fa` shows `۱۶ سال`; the birth date stays `2010-09-07`, because the date pattern uses ASCII digits.
- **A language with no bundle depends on the machine.** `spring.messages.fallback-to-system-locale` defaults to `true`, so `?lang=fr` shows the bundle of the JVM's default locale. Never write a scenario for a language the app does not ship.
- **`Visit` reads the system clock.** `new Visit()` sets the date to tomorrow with `LocalDate.now()`, and `Visit.isUpcoming()` compares with `LocalDate.now()`. The fake's copy of a visit calls the constructor and then sets the date, so the copy is right; a scenario with visits would still depend on the real day through `isUpcoming`, which is why the scenarios give pets no visits.
- **Empty cells in a Gherkin table are null** in Cucumber's `DataTable`. The steps read them as empty strings.
