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
package org.springframework.samples.petclinic.telem.steps;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.samples.petclinic.telem.fakes.RecordedRead;
import org.springframework.samples.petclinic.telem.support.TelemWorld;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

/**
 * Steps of the owner page flow ({@code GET /owners/{ownerId}}). Every step goes through
 * the {@link TelemWorld}. A Given may end with a reason after a comma; the reason is for
 * the reader and is not checked.
 */
public class OwnerPageSteps {

	private static final String DATE = "(\\d{4}-\\d{2}-\\d{2})";

	private static final String REASON = "(?:, .*)?";

	@Autowired
	private TelemWorld world;

	// Givens

	@Given("^the day is " + DATE + REASON + "$")
	public void theDayIs(String day) {
		this.world.setDay(LocalDate.parse(day));
	}

	@Given("the person has not chosen a language, so the page is in English")
	public void noLanguageChosen() {
		this.world.declareNoLanguageChosen();
	}

	@Given("the person reads the page in the language {string}")
	public void languageChosen(String code) {
		this.world.chooseLanguage(code);
	}

	@Given("the owner store holds owner {int}:")
	public void ownerStoreHoldsOwner(int ownerId, DataTable table) {
		Map<String, String> fields = table.asMap(String.class, String.class);
		List<String> expectedKeys = List.of("First name", "Last name", "Address", "City", "Telephone");
		if (!fields.keySet().equals(Set.copyOf(expectedKeys))) {
			throw new IllegalArgumentException(
					"The owner table needs exactly the rows " + expectedKeys + ", not " + fields.keySet());
		}
		this.world.seedOwner(ownerId, fields.get("First name"), fields.get("Last name"), fields.get("Address"),
				fields.get("City"), fields.get("Telephone"));
	}

	/**
	 * An owner whose details the scenario does not check. The address, city and telephone
	 * are George Franklin's from the sample data.
	 * @param ownerId the owner's ID
	 * @param firstName the first name
	 * @param lastName the last name
	 */
	@Given("^the owner store holds owner (\\d+), (\\S+) ([^,\\s]+)" + REASON + "$")
	public void ownerStoreHoldsOwnerNamed(int ownerId, String firstName, String lastName) {
		this.world.seedOwner(ownerId, firstName, lastName, "110 W. Liberty St.", "Madison", "6085551023");
	}

	@Given("^the owner store holds no owner (\\d+)" + REASON + "$")
	public void ownerStoreHoldsNoOwner(int ownerId) {
		// Nothing is seeded: the store is empty for every scenario until a Given fills
		// it.
	}

	@Given("^owner (\\d+) has the (\\w+) (\\S+), born " + DATE + REASON + "$")
	public void ownerHasPet(int ownerId, String type, String name, String birthDate) {
		this.world.addPet(ownerId, type, name, LocalDate.parse(birthDate));
	}

	@Given("^owner (\\d+) has the (\\w+) (\\S+), whose birth date is not known" + REASON + "$")
	public void ownerHasPetWithoutBirthDate(int ownerId, String type, String name) {
		this.world.addPet(ownerId, type, name, null);
	}

	@Given("^owner (\\d+) has no pets" + REASON + "$")
	public void ownerHasNoPets(int ownerId) {
		// Nothing is added: an owner in the store has no pets until a Given adds one.
	}

	@Given("the owner store fails on its first read")
	public void ownerStoreFailsOnFirstRead() {
		this.world.failOwnerStoreRead(1);
	}

	@Given("the owner page's reads of owner {int} are claimed by the default {string}")
	public void ownerPageReadsAreDefault(int ownerId, String name) {
		this.world.declareDefault(name, ownerId);
	}

	// When

	@When("a person opens the owner page of owner {int}")
	public void opensOwnerPage(int ownerId) {
		this.world.open("/owners/" + ownerId);
	}

	@When("a person opens the owner page at {string}")
	public void opensOwnerPageAt(String path) {
		this.world.open(path);
	}

	// Thens: outcome

	@Then("the owner's details are shown as:")
	public void ownersDetailsAre(DataTable expected) {
		Document page = this.world.page();
		Element table = page.selectFirst("table.table-striped");
		if (table == null) {
			throw new AssertionError("The page has no owner details table. Page:\n" + page.body());
		}
		List<List<String>> actual = new ArrayList<>();
		for (Element row : table.select("tr")) {
			actual.add(List.of(text(row.selectFirst("th")), text(row.selectFirst("td"))));
		}
		assertSameRows("The owner's details", expected, actual,
				"the owner table in owners/ownerDetails.html, or the labels name, address, city, telephone in the"
						+ " bundle for " + this.world.language());
	}

	@Then("the page lists the pets, in this order: {}")
	public void pageListsPets(String names) {
		List<String> expected = Arrays.asList(names.split(", "));
		List<String> actual = petDetails().stream().map(pairs -> pairs.isEmpty() ? "" : pairs.get(0).get(1)).toList();
		if (!expected.equals(actual)) {
			throw new AssertionError("The pets on the page are not the ones the scenario states, in its order.\n"
					+ "Expected: " + expected + "\nActual:   " + actual
					+ "\nLikely cause: the pets loop in owners/ownerDetails.html, or the order the owner store gives"
					+ " (name order, as Owner.pets is @OrderBy(\"name\")).");
		}
	}

	@Then("the page lists no pets")
	public void pageListsNoPets() {
		List<List<List<String>>> actual = petDetails();
		if (!actual.isEmpty()) {
			throw new AssertionError("The page lists pets, but the owner has none: " + actual);
		}
	}

	@Then("the pet {word} is shown as:")
	public void petIsShownAs(String name, DataTable expected) {
		List<List<List<String>>> pets = petDetails();
		List<List<String>> actual = pets.stream()
			.filter(pairs -> !pairs.isEmpty() && name.equals(pairs.get(0).get(1)))
			.findFirst()
			.orElseThrow(() -> new AssertionError("The page shows no pet named " + name + ". Pets shown: " + pets));
		assertSameRows("The pet " + name + "'s details", expected, actual,
				"the Age line (Pet.getAge with the model's 'today', the ageYears and ageMonths messages), or the"
						+ " dt/dd list in owners/ownerDetails.html, in the bundle for " + this.world.language());
	}

	@Then("no visits are shown for any pet")
	public void noVisitsShown() {
		Element pets = petsTable();
		List<String> visits = new ArrayList<>();
		for (Element visitsTable : pets.select("table.table-condensed")) {
			Elements rows = visitsTable.select("> tbody > tr");
			// The last row holds the Edit Pet and Add Visit links; every row before it is
			// a
			// visit.
			for (int i = 0; i < rows.size() - 1; i++) {
				visits.add(rows.get(i).text());
			}
		}
		if (!visits.isEmpty()) {
			throw new AssertionError("The page shows visits, but no pet has any: " + visits);
		}
	}

	@Then("the page is not shown, because the request failed with {word} {string}")
	public void requestFailed(String type, String message) {
		Throwable cause = this.world.claimFailure();
		if (!type.equals(cause.getClass().getSimpleName()) || !message.equals(cause.getMessage())) {
			throw new AssertionError("The request failed, but not as the scenario states.\nExpected: " + type + " \""
					+ message + "\"\nActual:   " + cause.getClass().getSimpleName() + " \"" + cause.getMessage()
					+ "\"\nLikely cause: OwnerController.findOwner or showOwner changed how a missing owner or a"
					+ " failing store is reported.", cause);
		}
	}

	@Then("the page is not shown, and the answer is HTTP {int} with an empty body")
	public void answerIsStatusWithEmptyBody(int status) {
		Map.Entry<Integer, String> answer = this.world.claimAnswer();
		if (answer.getKey() != status || !answer.getValue().isEmpty()) {
			throw new AssertionError("Expected HTTP " + status + " with an empty body, but the answer was HTTP "
					+ answer.getKey() + " with body '" + answer.getValue() + "'.");
		}
	}

	// Thens: reads

	@Then("the owner store was read for owner {int} twice, and found it both times [read-owner, read-owner]")
	public void ownerReadTwice(int ownerId) {
		for (int read = 1; read <= 2; read++) {
			expectOutcome(ownerId, read, RecordedRead.Outcome.FOUND);
		}
	}

	@Then("the owner store was read for owner {int} once, and did not find it")
	public void ownerReadOnceNotFound(int ownerId) {
		expectOutcome(ownerId, 1, RecordedRead.Outcome.NOT_FOUND);
	}

	@Then("the owner store was read for owner {int} once, and failed")
	public void ownerReadOnceFailed(int ownerId) {
		expectOutcome(ownerId, 1, RecordedRead.Outcome.FAILED);
	}

	// Helpers

	private void expectOutcome(int ownerId, int read, RecordedRead.Outcome outcome) {
		RecordedRead claimed = this.world.claimOwnerRead(ownerId);
		if (claimed.outcome() != outcome) {
			throw new AssertionError("Read " + read + " of owner " + ownerId + " was expected to be " + outcome
					+ ", but was " + claimed + ".");
		}
	}

	private Element petsTable() {
		Document page = this.world.page();
		Elements tables = page.select("table.table-striped");
		if (tables.size() != 2) {
			throw new AssertionError("The owner page should have two striped tables, owner details then pets, but has "
					+ tables.size() + ". Page:\n" + page.body());
		}
		return tables.get(1);
	}

	/**
	 * Every pet's dt/dd list, in page order: one list of [dt, dd] pairs per pet.
	 */
	private List<List<List<String>>> petDetails() {
		List<List<List<String>>> pets = new ArrayList<>();
		for (Element list : petsTable().select("dl.dl-horizontal")) {
			Elements children = list.children();
			List<List<String>> pairs = new ArrayList<>();
			for (int i = 0; i < children.size(); i += 2) {
				Element dt = children.get(i);
				Element dd = i + 1 < children.size() ? children.get(i + 1) : null;
				if (!"dt".equals(dt.tagName()) || dd == null || !"dd".equals(dd.tagName())) {
					throw new AssertionError("A pet's list is not dt/dd pairs: " + list.outerHtml());
				}
				pairs.add(List.of(dt.text(), dd.text()));
			}
			pets.add(pairs);
		}
		return pets;
	}

	private static void assertSameRows(String what, DataTable expectedTable, List<List<String>> actual,
			String likelyCause) {
		List<List<String>> expected = expectedTable.cells()
			.stream()
			.map(row -> row.stream().map(cell -> Objects.toString(cell, "")).toList())
			.toList();
		if (!expected.equals(actual)) {
			throw new AssertionError(what + " on the page are not what the scenario states.\nExpected: " + expected
					+ "\nActual:   " + actual + "\nLikely cause: " + likelyCause + ".");
		}
	}

	private static String text(Element element) {
		return element == null ? "" : element.text();
	}

}
