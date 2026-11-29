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
package org.springframework.samples.petclinic.telem.support;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Import;
import org.springframework.core.NestedExceptionUtils;
import org.springframework.samples.petclinic.owner.Owner;
import org.springframework.samples.petclinic.owner.Pet;
import org.springframework.samples.petclinic.owner.PetType;
import org.springframework.samples.petclinic.telem.fakes.FakeClock;
import org.springframework.samples.petclinic.telem.fakes.FakeOwnerRepository;
import org.springframework.samples.petclinic.telem.fakes.FakeRegistry;
import org.springframework.samples.petclinic.telem.fakes.RecordedRead;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import io.cucumber.spring.CucumberContextConfiguration;

/**
 * The Telem World for the owner pages: the Spring MVC slice of {@code OwnerController}
 * with the real templates and message bundles, the fakes in place of the owner store and
 * the clock, and MockMvc to drive the page.
 * <p>
 * Steps seed, configure and fail fakes only through this class. Per-scenario state is
 * kept in {@link ScenarioContext}, keyed by the scenario ID, so the World holds no state
 * of its own and scenarios can run in parallel.
 */
@CucumberContextConfiguration
@WebMvcTest(excludeFilters = @ComponentScan.Filter(type = FilterType.CUSTOM, classes = OtherControllersFilter.class))
@Import(TelemFakesConfiguration.class)
public class TelemWorld {

	/** The one default the owner page flow declares. */
	public static final String OWNER_PAGE_READS = "owner-page-reads";

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private FakeOwnerRepository owners;

	@Autowired
	private FakeClock clock;

	@Autowired
	private FakeRegistry fakes;

	// Scenario lifecycle, called by TelemHooks only

	void beginScenario() {
		ScenarioContext.begin(UUID.randomUUID().toString());
	}

	void finishScenario(boolean alreadyFailed) {
		String scenarioId = ScenarioContext.currentScenarioId();
		try {
			if (!alreadyFailed) {
				claimDeclaredDefaults();
				throwIfFailureUnclaimed();
				this.fakes.throwIfUnownedExist(scenarioId);
			}
		}
		finally {
			try {
				this.fakes.cleanup(scenarioId);
			}
			finally {
				ScenarioContext.end();
			}
		}
	}

	private void claimDeclaredDefaults() {
		for (Runnable claim : state().defaults.values()) {
			claim.run();
		}
	}

	private void throwIfFailureUnclaimed() {
		ScenarioState state = state();
		if (state.failure != null && !state.failureClaimed) {
			throw new AssertionError(
					"The request failed and no step of the scenario claims it: " + describe(state.failure)
							+ "\nLikely cause: a Given is missing, or the scenario should state the failure with"
							+ " 'Then the page is not shown, because the request failed with ...'.",
					state.failure);
		}
	}

	// Givens

	public void setDay(LocalDate day) {
		this.clock.setDay(scenarioId(), day);
	}

	public void declareNoLanguageChosen() {
		ScenarioState state = state();
		if (state.language != null) {
			throw new IllegalStateException(
					"The scenario chose the language " + state.language + " and also says the person chose none.");
		}
		state.languageDefaultDeclared = true;
	}

	public void chooseLanguage(String code) {
		ScenarioState state = state();
		if (state.languageDefaultDeclared) {
			throw new IllegalStateException("The scenario says the person chose no language, and also chose " + code);
		}
		state.language = code;
	}

	public void seedOwner(int ownerId, String firstName, String lastName, String address, String city,
			String telephone) {
		Owner owner = new Owner();
		owner.setId(ownerId);
		owner.setFirstName(firstName);
		owner.setLastName(lastName);
		owner.setAddress(address);
		owner.setCity(city);
		owner.setTelephone(telephone);
		state().owners.put(ownerId, owner);
		this.owners.seed(scenarioId(), ownerId, owner);
	}

	public void addPet(int ownerId, String type, String name, LocalDate birthDate) {
		ScenarioState state = state();
		Owner owner = state.owners.get(ownerId);
		if (owner == null) {
			throw new IllegalStateException(
					"The scenario gives owner " + ownerId + " a pet, but did not put that owner in the owner store.");
		}
		PetType petType = new PetType();
		petType.setName(type);
		Pet pet = new Pet();
		pet.setId(state.nextPetId++);
		pet.setName(name);
		pet.setType(petType);
		pet.setBirthDate(birthDate);
		owner.getPets().add(pet);
	}

	public void failOwnerStoreRead(int sequence) {
		this.owners.fail(scenarioId(), FakeOwnerRepository.FIND_BY_ID, sequence);
	}

	/**
	 * Declare the flow's one default: every scenario that opens owner {@code ownerId}'s
	 * page and finds it reads the owner twice, once for the model attribute and once for
	 * the page.
	 * @param name the default's name, {@link #OWNER_PAGE_READS}
	 * @param ownerId the owner the page reads
	 */
	public void declareDefault(String name, int ownerId) {
		if (!OWNER_PAGE_READS.equals(name)) {
			throw new IllegalArgumentException(
					"Unknown default '" + name + "'. The owner page flow declares only '" + OWNER_PAGE_READS + "'.");
		}
		state().defaults.put(name, () -> {
			for (int read = 1; read <= 2; read++) {
				RecordedRead claimed = claimOwnerRead(ownerId);
				if (claimed.outcome() != RecordedRead.Outcome.FOUND) {
					throw new AssertionError("The default '" + name + "' expects read " + read + " of owner " + ownerId
							+ " to find the owner, but it was " + claimed.outcome());
				}
			}
		});
	}

	// When

	public void open(String path) {
		ScenarioState state = state();
		if (state.requested) {
			throw new IllegalStateException("A scenario has one When; this one opened a page twice.");
		}
		state.requested = true;
		MockHttpServletRequestBuilder request = MockMvcRequestBuilders.get(path);
		if (state.language != null) {
			request.param("lang", state.language);
		}
		try {
			MvcResult result = this.mockMvc.perform(request).andReturn();
			state.status = result.getResponse().getStatus();
			state.body = result.getResponse().getContentAsString(StandardCharsets.UTF_8);
		}
		catch (Exception ex) {
			state.failure = ex;
		}
	}

	// Thens

	/**
	 * The page the person was shown.
	 * @return the parsed page
	 * @throws AssertionError when no page was shown
	 */
	public Document page() {
		ScenarioState state = state();
		if (!state.requested) {
			throw new IllegalStateException("The scenario has no When that opens a page.");
		}
		if (state.failure != null) {
			throw new AssertionError(
					"No page was shown: the request failed with " + describe(state.failure)
							+ "\nLikely cause: a Given is missing (see the message), or the owner store failed.",
					state.failure);
		}
		if (state.status != 200) {
			throw new AssertionError("No page was shown: the answer was HTTP " + state.status + " with body '"
					+ state.body + "'.\nLikely cause: the path or the owner ID is not what the page expects.");
		}
		if (state.page == null) {
			state.page = Jsoup.parse(state.body);
		}
		return state.page;
	}

	/**
	 * Claim the request's failure.
	 * @return the most specific cause
	 * @throws AssertionError when the request did not fail
	 */
	public Throwable claimFailure() {
		ScenarioState state = state();
		if (state.failure == null) {
			throw new AssertionError("The scenario expects the request to fail, but it answered HTTP " + state.status
					+ ".\nLikely cause: the owner store found the owner, or the failure was handled.");
		}
		state.failureClaimed = true;
		return NestedExceptionUtils.getMostSpecificCause(state.failure);
	}

	/**
	 * The answer, when it was not a page: the status and the body.
	 * @return the status, then the body
	 */
	public Map.Entry<Integer, String> claimAnswer() {
		ScenarioState state = state();
		if (state.failure != null) {
			throw new AssertionError("The request failed with " + describe(state.failure), state.failure);
		}
		return Map.entry(state.status, state.body);
	}

	public RecordedRead claimOwnerRead(int ownerId) {
		return this.owners.takeOwnershipOfRead(scenarioId(), FakeOwnerRepository.OWNERS, ownerId);
	}

	public String language() {
		return state().language == null ? "none chosen (English)" : state().language;
	}

	// Helpers

	private static String scenarioId() {
		return ScenarioContext.currentScenarioId();
	}

	private static ScenarioState state() {
		return ScenarioContext.currentState();
	}

	private static String describe(Throwable failure) {
		List<String> chain = new ArrayList<>();
		for (Throwable t = failure; t != null; t = t.getCause()) {
			chain.add(t.getClass().getSimpleName() + ": " + t.getMessage());
			if (t.getCause() == t) {
				break;
			}
		}
		return String.join("\n  caused by ", chain);
	}

}
