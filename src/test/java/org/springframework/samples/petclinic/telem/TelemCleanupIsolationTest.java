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
package org.springframework.samples.petclinic.telem;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.samples.petclinic.owner.Owner;
import org.springframework.samples.petclinic.telem.fakes.FakeClock;
import org.springframework.samples.petclinic.telem.fakes.FakeOwnerRepository;
import org.springframework.samples.petclinic.telem.fakes.FakeRegistry;
import org.springframework.samples.petclinic.telem.fakes.RecordedRead;
import org.springframework.samples.petclinic.telem.support.ScenarioContext;

/**
 * Self-check 5 of the Telem method (AC-07 of
 * {@code .foundry/changes/CHG-0002/intent.yaml}): what scenario A seeded and recorded is
 * gone after A's cleanup, while scenario B's is intact. Also the ownership contract that
 * the unowned check relies on.
 */
class TelemCleanupIsolationTest {

	private static final String A = "scenario-A";

	private static final String B = "scenario-B";

	private final FakeOwnerRepository owners = new FakeOwnerRepository();

	private final FakeClock clock = new FakeClock();

	private final FakeRegistry fakes = new FakeRegistry(List.of(this.owners, this.clock));

	@AfterEach
	void endScenario() {
		ScenarioContext.end();
	}

	@Test
	void cleanupOfOneScenarioLeavesTheOtherIntact() {
		this.owners.seed(A, 1, owner("Alice"));
		this.owners.seed(B, 1, owner("Bob"));
		this.clock.setDay(A, LocalDate.of(2026, 1, 1));
		this.clock.setDay(B, LocalDate.of(2026, 11, 28));
		readOwnerOne(A);
		readOwnerOne(B);

		this.fakes.cleanup(A);

		// A's read is gone; B's is still there, unclaimed.
		assertThatCode(() -> this.fakes.throwIfUnownedExist(A)).doesNotThrowAnyException();
		assertThatThrownBy(() -> this.fakes.throwIfUnownedExist(B)).isInstanceOf(AssertionError.class)
			.hasMessageContaining(FakeRegistry.UNOWNED_MESSAGE)
			.hasMessageContaining("read owners.findById(1) -> FOUND (unclaimed)");
		assertThat(this.owners.takeOwnershipOfRead(B, FakeOwnerRepository.OWNERS, 1).outcome())
			.isEqualTo(RecordedRead.Outcome.FOUND);

		// A's seed and day are gone.
		ScenarioContext.begin(A);
		assertThat(this.owners.repository().findById(1)).isEmpty();
		assertThatThrownBy(() -> LocalDate.now(this.clock)).isInstanceOf(IllegalStateException.class)
			.hasMessageContaining("did not set the day");
		ScenarioContext.end();

		// B's seed and day are intact.
		ScenarioContext.begin(B);
		assertThat(this.owners.repository().findById(1)).get().extracting(Owner::getFirstName).isEqualTo("Bob");
		assertThat(LocalDate.now(this.clock)).isEqualTo(LocalDate.of(2026, 11, 28));
		ScenarioContext.end();

		this.fakes.cleanup(B);
	}

	@Test
	void ownershipNeedsAnUnclaimedReadOfTheExactKey() {
		this.owners.seed(A, 1, owner("Alice"));
		readOwnerOne(A);

		assertThatThrownBy(() -> this.owners.takeOwnershipOfRead(A, FakeOwnerRepository.OWNERS, 2))
			.isInstanceOf(AssertionError.class)
			.hasMessageContaining("no unclaimed read of owners for key 2");
		assertThat(this.owners.takeOwnershipOfRead(A, FakeOwnerRepository.OWNERS, 1).outcome())
			.isEqualTo(RecordedRead.Outcome.FOUND);
		assertThatThrownBy(() -> this.owners.takeOwnershipOfRead(A, FakeOwnerRepository.OWNERS, 1))
			.isInstanceOf(AssertionError.class)
			.hasMessageContaining("read owners.findById(1) -> FOUND (claimed)");
		assertThatCode(() -> this.fakes.throwIfUnownedExist(A)).doesNotThrowAnyException();

		this.fakes.cleanup(A);
	}

	@Test
	void aFakeRefusesACallOutsideAScenario() {
		ScenarioContext.end();
		assertThatThrownBy(() -> this.owners.repository().findById(1)).isInstanceOf(IllegalStateException.class)
			.hasMessageContaining("no scenario is active");
	}

	@Test
	void anOperationTheFakeDoesNotImplementNamesItself() {
		ScenarioContext.begin(A);
		assertThatThrownBy(() -> this.owners.repository().save(new Owner()))
			.isInstanceOf(UnsupportedOperationException.class)
			.hasMessageContaining("OwnerRepository.save(Object) is not faked");
		this.fakes.cleanup(A);
	}

	private void readOwnerOne(String scenarioId) {
		ScenarioContext.begin(scenarioId);
		this.owners.repository().findById(1);
		ScenarioContext.end();
	}

	private static Owner owner(String firstName) {
		Owner owner = new Owner();
		owner.setId(1);
		owner.setFirstName(firstName);
		owner.setLastName("Test");
		return owner;
	}

}
