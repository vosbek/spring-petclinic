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
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase.Replace;
import org.springframework.dao.InvalidDataAccessApiUsageException;
import org.springframework.samples.petclinic.owner.Owner;
import org.springframework.samples.petclinic.owner.OwnerRepository;
import org.springframework.samples.petclinic.owner.Pet;
import org.springframework.samples.petclinic.owner.PetType;
import org.springframework.samples.petclinic.owner.Visit;
import org.springframework.samples.petclinic.telem.fakes.FakeOwnerRepository;
import org.springframework.samples.petclinic.telem.support.ScenarioContext;

/**
 * Parity of {@link FakeOwnerRepository#repository()} with the real
 * {@link OwnerRepository} on the H2 database the application ships with, for the one
 * operation the fake implements, {@code findById}: an owner that exists (with pets and
 * visits, to check their order), one that does not, and a null ID.
 * <p>
 * The fake is seeded with what {@code db/h2/data.sql} holds for owner 6, with the pets
 * and visits deliberately out of order.
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = Replace.NONE)
class TelemOwnerRepositoryParityTest {

	private static final String SCENARIO = "parity";

	@Autowired
	private OwnerRepository real;

	private final FakeOwnerRepository fake = new FakeOwnerRepository();

	@BeforeEach
	void seedFake() {
		ScenarioContext.begin(SCENARIO);
		Owner jean = new Owner();
		jean.setId(6);
		jean.setFirstName("Jean");
		jean.setLastName("Coleman");
		jean.setAddress("105 N. Lake St.");
		jean.setCity("Monona");
		jean.setTelephone("6085552654");
		Pet samantha = pet(7, "Samantha", LocalDate.of(2012, 9, 4));
		samantha.addVisit(visit(4, LocalDate.of(2013, 1, 4), "spayed"));
		samantha.addVisit(visit(1, LocalDate.of(2013, 1, 1), "rabies shot"));
		Pet max = pet(8, "Max", LocalDate.of(2012, 9, 4));
		max.addVisit(visit(3, LocalDate.of(2013, 1, 3), "neutered"));
		max.addVisit(visit(2, LocalDate.of(2013, 1, 2), "rabies shot"));
		jean.getPets().add(samantha);
		jean.getPets().add(max);
		this.fake.seed(SCENARIO, 6, jean);
	}

	@AfterEach
	void endScenario() {
		this.fake.cleanup(SCENARIO);
		ScenarioContext.end();
	}

	@Test
	void anOwnerThatExistsIsTheSameOwnerWithPetsAndVisitsInTheSameOrder() {
		List<String> real = describe(this.real.findById(6));
		List<String> fake = describe(this.fake.repository().findById(6));
		assertThat(real).as("the real repository's owner 6, from db/h2/data.sql").isNotEmpty();
		assertThat(fake).isEqualTo(real);
	}

	@Test
	void anOwnerThatDoesNotExistIsEmptyInBoth() {
		assertThat(this.real.findById(999)).isEmpty();
		assertThat(this.fake.repository().findById(999)).isEmpty();
	}

	@Test
	void aNullIdIsRefusedTheSameWayByBoth() {
		assertThatThrownBy(() -> this.real.findById(null)).isInstanceOf(InvalidDataAccessApiUsageException.class);
		assertThatThrownBy(() -> this.fake.repository().findById(null))
			.isInstanceOf(InvalidDataAccessApiUsageException.class);
	}

	private static List<String> describe(Optional<Owner> found) {
		if (found.isEmpty()) {
			return List.of();
		}
		Owner owner = found.get();
		List<String> lines = new ArrayList<>();
		lines.add("owner " + owner.getId() + " " + owner.getFirstName() + " " + owner.getLastName() + ", "
				+ owner.getAddress() + ", " + owner.getCity() + ", " + owner.getTelephone());
		for (Pet pet : owner.getPets()) {
			lines.add("  pet " + pet.getId() + " " + pet.getName() + " " + pet.getBirthDate() + " "
					+ pet.getType().getName());
			for (Visit visit : pet.getVisits()) {
				lines.add("    visit " + visit.getId() + " " + visit.getDate() + " " + visit.getDescription());
			}
		}
		return lines;
	}

	private static Pet pet(int id, String name, LocalDate birthDate) {
		PetType cat = new PetType();
		cat.setId(1);
		cat.setName("cat");
		Pet pet = new Pet();
		pet.setId(id);
		pet.setName(name);
		pet.setBirthDate(birthDate);
		pet.setType(cat);
		return pet;
	}

	private static Visit visit(int id, LocalDate date, String description) {
		Visit visit = new Visit();
		visit.setId(id);
		visit.setDate(date);
		visit.setDescription(description);
		return visit;
	}

}
