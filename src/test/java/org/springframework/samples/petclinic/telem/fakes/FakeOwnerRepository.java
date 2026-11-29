/*
 * Copyright 2012-2026 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.springframework.samples.petclinic.telem.fakes;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.dao.InvalidDataAccessApiUsageException;
import org.springframework.samples.petclinic.owner.Owner;
import org.springframework.samples.petclinic.owner.OwnerRepository;
import org.springframework.samples.petclinic.owner.Pet;
import org.springframework.samples.petclinic.owner.PetType;
import org.springframework.samples.petclinic.owner.Visit;
import org.springframework.samples.petclinic.telem.support.ScenarioContext;

/**
 * An in-memory {@link OwnerRepository}, per scenario.
 * <p>
 * Implemented: {@code findById}, the only method the owner page calls. Parity with the
 * real repository on H2 is in {@code TelemOwnerRepositoryParityTest}. Every other method
 * is a crash stub that names itself.
 * <p>
 * Every read is logged, and a scenario claims it with {@link #takeOwnershipOfRead}. A
 * read returns a copy of the seeded owner with the pets in name order and each pet's
 * visits in date order, as the JPA mapping's {@code @OrderBy} does.
 */
public final class FakeOwnerRepository implements TelemFake {

	/** The destination name of the owner store, as the scenarios claim it. */
	public static final String OWNERS = "owners";

	/** The one operation this fake implements. */
	public static final String FIND_BY_ID = "findById";

	private final Map<String, Map<Integer, Owner>> seeds = new ConcurrentHashMap<>();

	private final Map<String, List<Entry>> reads = new ConcurrentHashMap<>();

	private final Map<String, Map<String, Set<Integer>>> failures = new ConcurrentHashMap<>();

	private final Map<String, Map<String, Integer>> sequences = new ConcurrentHashMap<>();

	private final OwnerRepository repository;

	public FakeOwnerRepository() {
		this.repository = (OwnerRepository) Proxy.newProxyInstance(OwnerRepository.class.getClassLoader(),
				new Class<?>[] { OwnerRepository.class }, new Handler());
	}

	/**
	 * The fake as the {@link OwnerRepository} the application is given.
	 * @return the repository
	 */
	public OwnerRepository repository() {
		return this.repository;
	}

	/**
	 * Put an owner in the scenario's store. The owner is copied when it is read, so the
	 * scenario may add pets after seeding.
	 * @param scenarioId the scenario
	 * @param key the owner's ID
	 * @param owner the owner
	 */
	public void seed(String scenarioId, Integer key, Owner owner) {
		this.seeds.computeIfAbsent(scenarioId, id -> new ConcurrentHashMap<>()).put(key, owner);
	}

	/**
	 * Make a call fail.
	 * @param scenarioId the scenario
	 * @param operation the method, for example {@link #FIND_BY_ID}
	 * @param sequence which call of that method fails, counting from 1
	 */
	public void fail(String scenarioId, String operation, int sequence) {
		this.failures.computeIfAbsent(scenarioId, id -> new ConcurrentHashMap<>())
			.computeIfAbsent(operation, op -> ConcurrentHashMap.newKeySet())
			.add(sequence);
	}

	/**
	 * Claim the first unclaimed read of the key.
	 * @param scenarioId the scenario
	 * @param destination the store, {@link #OWNERS}
	 * @param key the exact key that was read
	 * @return the claimed read
	 * @throws AssertionError when no unclaimed read of that key exists
	 */
	public RecordedRead takeOwnershipOfRead(String scenarioId, String destination, Object key) {
		List<Entry> log = this.reads.getOrDefault(scenarioId, List.of());
		synchronized (log) {
			for (Entry entry : log) {
				if (!entry.owned && entry.read.destination().equals(destination) && entry.read.key().equals(key)) {
					entry.owned = true;
					return entry.read;
				}
			}
			throw new AssertionError("TELEM FakeOwnerRepository: no unclaimed read of " + destination + " for key "
					+ key + ". Reads recorded in this scenario: " + describe(log, false)
					+ ". Likely cause: the page no longer reads this owner, reads it fewer times, or reads another key.");
		}
	}

	@Override
	public String name() {
		return "FakeOwnerRepository";
	}

	@Override
	public void throwIfUnownedExist(String scenarioId) {
		List<Entry> log = this.reads.getOrDefault(scenarioId, List.of());
		synchronized (log) {
			String unowned = describe(log, true);
			if (!unowned.isEmpty()) {
				throw new AssertionError(name() + ": " + unowned);
			}
		}
	}

	@Override
	public void cleanup(String scenarioId) {
		this.seeds.remove(scenarioId);
		this.reads.remove(scenarioId);
		this.failures.remove(scenarioId);
		this.sequences.remove(scenarioId);
	}

	private static String describe(List<Entry> log, boolean onlyUnowned) {
		return log.stream()
			.filter(entry -> !onlyUnowned || !entry.owned)
			.map(entry -> entry.read + (entry.owned ? " (claimed)" : " (unclaimed)"))
			.collect(Collectors.joining(", "));
	}

	private Optional<Owner> findById(Object id) {
		if (id == null) {
			// What Spring Data JPA answers for a null ID, translated by the repository
			// proxy.
			throw new InvalidDataAccessApiUsageException("The given id must not be null");
		}
		String scenarioId = ScenarioContext.currentScenarioId();
		int sequence = nextSequence(scenarioId, FIND_BY_ID);
		Owner seeded = this.seeds.getOrDefault(scenarioId, Map.of()).get(id);
		if (this.failures.getOrDefault(scenarioId, Map.of()).getOrDefault(FIND_BY_ID, Set.of()).contains(sequence)) {
			log(scenarioId, new RecordedRead(OWNERS, FIND_BY_ID, id, RecordedRead.Outcome.FAILED));
			throw new DataAccessResourceFailureException(
					"TELEM FakeOwnerRepository: call " + sequence + " of findById failed, as the scenario asked");
		}
		log(scenarioId, new RecordedRead(OWNERS, FIND_BY_ID, id,
				seeded == null ? RecordedRead.Outcome.NOT_FOUND : RecordedRead.Outcome.FOUND));
		return Optional.ofNullable(seeded).map(FakeOwnerRepository::copyOf);
	}

	private int nextSequence(String scenarioId, String operation) {
		return this.sequences.computeIfAbsent(scenarioId, id -> new ConcurrentHashMap<>())
			.merge(operation, 1, Integer::sum);
	}

	private void log(String scenarioId, RecordedRead read) {
		List<Entry> log = this.reads.computeIfAbsent(scenarioId, id -> new ArrayList<>());
		synchronized (log) {
			log.add(new Entry(read));
		}
	}

	/**
	 * A copy of the owner as the JPA repository would load it: pets in name order, each
	 * pet's visits in date order.
	 */
	static Owner copyOf(Owner source) {
		Owner owner = new Owner();
		owner.setId(source.getId());
		owner.setFirstName(source.getFirstName());
		owner.setLastName(source.getLastName());
		owner.setAddress(source.getAddress());
		owner.setCity(source.getCity());
		owner.setTelephone(source.getTelephone());
		source.getPets()
			.stream()
			.sorted(Comparator.comparing(Pet::getName, Comparator.nullsFirst(Comparator.naturalOrder())))
			.map(FakeOwnerRepository::copyOf)
			.forEach(owner.getPets()::add);
		return owner;
	}

	private static Pet copyOf(Pet source) {
		Pet pet = new Pet();
		pet.setId(source.getId());
		pet.setName(source.getName());
		pet.setBirthDate(source.getBirthDate());
		if (source.getType() != null) {
			PetType type = new PetType();
			type.setId(source.getType().getId());
			type.setName(source.getType().getName());
			pet.setType(type);
		}
		source.getVisits()
			.stream()
			.sorted(Comparator.comparing(Visit::getDate, Comparator.nullsFirst(Comparator.naturalOrder())))
			.map(FakeOwnerRepository::copyOf)
			.forEach(pet::addVisit);
		return pet;
	}

	private static Visit copyOf(Visit source) {
		Visit visit = new Visit();
		visit.setId(source.getId());
		visit.setDate(source.getDate());
		visit.setDescription(source.getDescription());
		return visit;
	}

	private static final class Entry {

		private final RecordedRead read;

		private boolean owned;

		private Entry(RecordedRead read) {
			this.read = read;
		}

	}

	private final class Handler implements InvocationHandler {

		@Override
		public Object invoke(Object proxy, Method method, Object[] args) {
			if (method.getDeclaringClass() == Object.class) {
				return switch (method.getName()) {
					case "equals" -> proxy == args[0];
					case "hashCode" -> System.identityHashCode(proxy);
					default -> "FakeOwnerRepository (Telem)";
				};
			}
			if (FIND_BY_ID.equals(method.getName()) && args != null && args.length == 1) {
				return findById(args[0]);
			}
			throw new UnsupportedOperationException("TELEM FakeOwnerRepository: OwnerRepository." + method.getName()
					+ Arrays.stream(method.getParameterTypes())
						.map(Class::getSimpleName)
						.collect(Collectors.joining(", ", "(", ")"))
					+ " is not faked. The code under test called it. Implement it in FakeOwnerRepository, with a"
					+ " parity test against the real repository, before a scenario relies on it.");
		}

	}

}
