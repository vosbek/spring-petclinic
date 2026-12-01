/*
 * Copyright 2012-2025 the original author or authors.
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
package org.springframework.samples.petclinic.owner;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OwnerTests {

	@Test
	void addPetAddsPersistedPet() {
		Owner owner = new Owner();
		Pet pet = new Pet();
		pet.setId(5);
		pet.setName("Buddy");

		owner.addPet(pet);

		assertTrue(owner.getPets().contains(pet));
		assertEquals(1, owner.getPets().size());
	}

	@Test
	void addPetDoesNotAddDuplicatePet() {
		Owner owner = new Owner();
		Pet pet = new Pet();
		pet.setId(5);
		pet.setName("Buddy");

		owner.addPet(pet);
		owner.addPet(pet);

		assertEquals(1, owner.getPets().size());
	}

	// Covers C2, C3
	@Test
	void lastVisitDateIsWorkedOutFromAllPetsPastVisits() {
		Owner owner = new Owner();
		Pet cat = new Pet();
		cat.setId(1);
		cat.addVisit(visitOn(LocalDate.of(2024, 3, 1)));
		Pet dog = new Pet();
		dog.setId(2);
		dog.addVisit(visitOn(LocalDate.of(2025, 6, 15)));
		dog.addVisit(visitOn(LocalDate.of(2023, 1, 10)));
		dog.addVisit(visitOn(LocalDate.now().plusDays(7)));
		owner.addPet(cat);
		owner.addPet(dog);

		assertEquals(LocalDate.of(2025, 6, 15), owner.getLastVisitDate());
	}

	// Covers C2, C3
	@Test
	void lastVisitDateIsNullWhenOwnerHasNeverVisited() {
		Owner owner = new Owner();
		Pet pet = new Pet();
		pet.setId(1);
		owner.addPet(pet);

		assertNull(owner.getLastVisitDate());
		assertNull(new Owner().getLastVisitDate());
	}

	private static Visit visitOn(LocalDate date) {
		Visit visit = new Visit();
		visit.setDate(date);
		return visit;
	}

}
