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

import java.util.LinkedHashMap;
import java.util.Map;

import org.jsoup.nodes.Document;
import org.springframework.samples.petclinic.owner.Owner;

/**
 * What one scenario has set up and what its request returned. Kept in
 * {@link ScenarioContext}, keyed by the scenario ID. Only the World reads and writes it.
 */
public final class ScenarioState {

	final String scenarioId;

	/** The language the person chose with {@code ?lang=}, or null when none. */
	String language;

	boolean languageDefaultDeclared;

	final Map<Integer, Owner> owners = new LinkedHashMap<>();

	int nextPetId = 1;

	/** Named defaults, claimed by the {@code @After} hook in declaration order. */
	final Map<String, Runnable> defaults = new LinkedHashMap<>();

	boolean requested;

	int status;

	String body;

	Document page;

	Exception failure;

	boolean failureClaimed;

	ScenarioState(String scenarioId) {
		this.scenarioId = scenarioId;
	}

}
