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
import java.time.Period;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.samples.petclinic.model.NamedEntity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

/**
 * Simple business object representing a pet.
 *
 * @author Ken Krebs
 * @author Juergen Hoeller
 * @author Sam Brannen
 * @author Wick Dynex
 */
@Entity
@Table(name = "pets")
public class Pet extends NamedEntity {

	@Column
	@DateTimeFormat(pattern = "yyyy-MM-dd")
	private LocalDate birthDate;

	@ManyToOne
	@JoinColumn(name = "type_id")
	private PetType type;

	@OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER, orphanRemoval = true)
	@JoinColumn(name = "pet_id")
	@OrderBy("date ASC")
	private final Set<Visit> visits = new LinkedHashSet<>();

	public void setBirthDate(LocalDate birthDate) {
		this.birthDate = birthDate;
	}

	public LocalDate getBirthDate() {
		return this.birthDate;
	}

	/**
	 * Return the pet's age in whole years, or null if the birth date is unknown.
	 */
	public Integer getAgeInYears() {
		return getAgeInYears(LocalDate.now());
	}

	Integer getAgeInYears(LocalDate today) {
		return (this.birthDate == null) ? null : Period.between(this.birthDate, today).getYears();
	}

	/**
	 * Return the pet's age in whole months, or null if the birth date is unknown.
	 */
	public Integer getAgeInMonths() {
		return getAgeInMonths(LocalDate.now());
	}

	Integer getAgeInMonths(LocalDate today) {
		return (this.birthDate == null) ? null : (int) Period.between(this.birthDate, today).toTotalMonths();
	}

	public PetType getType() {
		return this.type;
	}

	public void setType(PetType type) {
		this.type = type;
	}

	public Collection<Visit> getVisits() {
		return this.visits;
	}

	public void addVisit(Visit visit) {
		getVisits().add(visit);
	}

	/**
	 * Return the visit with the given id, or null if this pet has no such visit.
	 * @param id to look up
	 * @return the visit if found
	 */
	public Visit getVisit(Integer id) {
		for (Visit visit : getVisits()) {
			if (Objects.equals(visit.getId(), id)) {
				return visit;
			}
		}
		return null;
	}

	/**
	 * Remove a visit from this pet. The visit row is deleted when the owner is saved.
	 * @param visit to remove
	 */
	public void removeVisit(Visit visit) {
		getVisits().remove(visit);
	}

}
