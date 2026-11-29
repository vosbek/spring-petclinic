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
package org.springframework.samples.petclinic.telem.fakes;

import java.util.ArrayList;
import java.util.List;

/**
 * Every fake of the Telem run, for the checks that cover all of them.
 */
public final class FakeRegistry {

	/** The registry-wide unowned check fails with this message first. */
	public static final String UNOWNED_MESSAGE = "No unowned IO changes should remain";

	private final List<TelemFake> fakes;

	public FakeRegistry(List<TelemFake> fakes) {
		this.fakes = List.copyOf(fakes);
	}

	/**
	 * Fail when any fake holds an unclaimed datum for the scenario.
	 * @param scenarioId the scenario
	 * @throws AssertionError listing every unclaimed datum of every fake
	 */
	public void throwIfUnownedExist(String scenarioId) {
		List<String> unowned = new ArrayList<>();
		for (TelemFake fake : this.fakes) {
			try {
				fake.throwIfUnownedExist(scenarioId);
			}
			catch (AssertionError ex) {
				unowned.add(ex.getMessage());
			}
		}
		if (!unowned.isEmpty()) {
			throw new AssertionError(
					UNOWNED_MESSAGE + ". The scenario did not claim:\n  " + String.join("\n  ", unowned)
							+ "\nLikely cause: the page now reads or writes something the scenario does not state,"
							+ " or a Then that claims it is missing. Add the Then, or a named default if every scenario"
							+ " of the flow produces it.");
		}
	}

	/**
	 * Clean up every fake for the scenario, even when one cleanup fails.
	 * @param scenarioId the scenario
	 */
	public void cleanup(String scenarioId) {
		RuntimeException first = null;
		for (TelemFake fake : this.fakes) {
			try {
				fake.cleanup(scenarioId);
			}
			catch (RuntimeException ex) {
				if (first == null) {
					first = new IllegalStateException("TELEM: cleanup failed for " + fake.name(), ex);
				}
				else {
					first.addSuppressed(ex);
				}
			}
		}
		if (first != null) {
			throw first;
		}
	}

}
