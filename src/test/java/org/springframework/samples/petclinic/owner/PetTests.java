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

class PetTests {

	private static final LocalDate TODAY = LocalDate.of(2026, 11, 30);

	// Covers C1
	@Test
	void ageInYearsCountsWholeYearsOnly() {
		Pet pet = new Pet();
		pet.setBirthDate(LocalDate.of(2023, 12, 1));
		assertEquals(2, pet.getAgeInYears(TODAY));
		pet.setBirthDate(LocalDate.of(2023, 11, 30));
		assertEquals(3, pet.getAgeInYears(TODAY));
	}

	// Covers C2
	@Test
	void ageInMonthsForPetUnderOneYear() {
		Pet pet = new Pet();
		pet.setBirthDate(LocalDate.of(2026, 6, 15));
		assertEquals(0, pet.getAgeInYears(TODAY));
		assertEquals(5, pet.getAgeInMonths(TODAY));
	}

	// Covers C3
	@Test
	void noAgeWithoutBirthDate() {
		Pet pet = new Pet();
		assertNull(pet.getAgeInYears(TODAY));
		assertNull(pet.getAgeInMonths(TODAY));
	}

}
