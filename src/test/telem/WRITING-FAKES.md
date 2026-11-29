# Writing Telem fakes in spring-petclinic

Based on the Telem methodology (https://github.com/omervk/telem), adapted from telem-seed at commit `4995a9d` (https://github.com/forter/telem-seed, CC BY 4.0 for prose, MIT for code). The rules are core 2 of Foundry's pack skill `telem-method`.

## The fakes

| Fake | Stands for | Implemented | Parity |
|---|---|---|---|
| `telem.fakes.FakeOwnerRepository` | `owner.OwnerRepository` (Spring Data JPA) | `findById` | `telem.TelemOwnerRepositoryParityTest`: found (with pets and visits out of order), not found, null ID, on H2 |
| `telem.fakes.FakeClock` | `java.time.Clock` given to `OwnerController` | `instant`, `getZone`, `withZone` | none needed: it answers the day the scenario sets |

Both are beans of `telem.support.TelemFakesConfiguration`, `@Primary`, in the Cucumber context only. Neither is a `@Component`, so no other test's component scan picks them up.

## Contract of a fake that records

- State per scenario ID, read from `telem.support.ScenarioContext`. A call with no active scenario throws.
- `seed(scenarioId, key, data)`, `fail(scenarioId, operation, sequence)`, `takeOwnershipOfRead(scenarioId, destination, key)`, `throwIfUnownedExist(scenarioId)`, `cleanup(scenarioId)`.
- Ownership needs the exact key and an unclaimed record; it throws otherwise, and it marks what it claims. Records are immutable (`RecordedRead`), so a claim hands out the record itself.
- No call counts or inspection methods. To state that the page reads an owner twice, claim twice; a third read would fail the unowned check.
- A read returns a copy of what was seeded, ordered as JPA orders it (`Owner.pets` by name, `Pet.visits` by date).
- Every method that is not implemented is a crash stub: `TELEM FakeOwnerRepository: OwnerRepository.save(Object) is not faked ...`. Implement a method, with its parity case, before a scenario relies on it.
- Register a new fake in `FakeRegistry` (in `TelemFakesConfiguration`), so the unowned check and the cleanup cover it.

## A new repository fake

Copy the shape of `FakeOwnerRepository`: a `java.lang.reflect.Proxy` of the repository interface, the `Object` methods answered, the implemented methods dispatched by name, everything else a crash stub. Write its parity test with `@DataJpaTest` and `@AutoConfigureTestDatabase(replace = Replace.NONE)`, so it runs on the H2 database the app ships with and its `db/h2/data.sql`.

## The network block

`telem.support.NetworkBlock` replaces the default `ProxySelector` in `@BeforeAll` and puts the previous one back in `@AfterAll`. `HttpURLConnection` and `java.net.Socket` consult it before they connect, so any client built on them fails with `TELEM NETWORK BLOCK: ...`.

Residual, not caught: a client that skips the default proxy selector, such as a raw `SocketChannel` or a JDK `HttpClient` built with `Proxy.NO_PROXY`. On JDK 18 and later an `InetAddressResolverProvider` could close that gap; this project targets Java 17, so it cannot.
