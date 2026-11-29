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

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.Period;

import org.junit.jupiter.api.Test;

/**
 * Tests for {@link Pet#getAge(LocalDate)}, with the day fixed.
 */
class PetAgeTests {

	private static final LocalDate TODAY = LocalDate.of(2026, 11, 28);

	private static Pet petBorn(LocalDate birthDate) {
		Pet pet = new Pet();
		pet.setBirthDate(birthDate);
		return pet;
	}

	@Test
	void ageIsWholeYears() {
		// AC-01: Leo, born 2010-09-07
		assertThat(petBorn(LocalDate.of(2010, 9, 7)).getAge(TODAY)).isEqualTo(Period.ofYears(16));
	}

	@Test
	void ageIsMonthsUnderOneYear() {
		// AC-02: born 2026-03-15
		assertThat(petBorn(LocalDate.of(2026, 3, 15)).getAge(TODAY)).isEqualTo(Period.ofMonths(8));
	}

	@Test
	void ageDoesNotCountBirthdayBeforeItComes() {
		// AC-03: born 2010-11-29, the day before its birthday
		assertThat(petBorn(LocalDate.of(2010, 11, 29)).getAge(TODAY)).isEqualTo(Period.ofYears(15));
	}

	@Test
	void ageIsNullWithoutBirthDate() {
		assertThat(petBorn(null).getAge(TODAY)).isNull();
	}

}
