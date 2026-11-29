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

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The scenario that runs on this thread, and its state. A leaf: it depends on nothing
 * else in the harness, so fakes can use it.
 * <p>
 * MockMvc runs the controller on the test's thread, so a {@link ThreadLocal} is enough to
 * tell a fake which scenario a call belongs to, also when scenarios run in parallel.
 */
public final class ScenarioContext {

	private static final ThreadLocal<String> CURRENT = new ThreadLocal<>();

	private static final Map<String, ScenarioState> STATES = new ConcurrentHashMap<>();

	private ScenarioContext() {
	}

	/**
	 * Make the given scenario the active one on this thread.
	 * @param scenarioId a new, unique scenario ID
	 */
	public static void begin(String scenarioId) {
		CURRENT.set(scenarioId);
		STATES.put(scenarioId, new ScenarioState(scenarioId));
	}

	/**
	 * End the active scenario on this thread and forget its state.
	 */
	public static void end() {
		String scenarioId = CURRENT.get();
		if (scenarioId != null) {
			STATES.remove(scenarioId);
		}
		CURRENT.remove();
	}

	/**
	 * The active scenario's ID.
	 * @return the scenario ID
	 * @throws IllegalStateException when no scenario is active on this thread
	 */
	public static String currentScenarioId() {
		String scenarioId = CURRENT.get();
		if (scenarioId == null) {
			throw new IllegalStateException("TELEM: no scenario is active on thread " + Thread.currentThread().getName()
					+ ". The fakes answer only inside a Telem scenario. The @Before hook in TelemHooks starts one;"
					+ " a JUnit test of a fake calls ScenarioContext.begin(id) first.");
		}
		return scenarioId;
	}

	/**
	 * The active scenario's state.
	 * @return the state
	 * @throws IllegalStateException when no scenario is active on this thread
	 */
	public static ScenarioState currentState() {
		String scenarioId = currentScenarioId();
		ScenarioState state = STATES.get(scenarioId);
		if (state == null) {
			throw new IllegalStateException("TELEM: scenario " + scenarioId + " has no state. It was ended already.");
		}
		return state;
	}

}
