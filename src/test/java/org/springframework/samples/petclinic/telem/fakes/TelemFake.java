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

/**
 * What every Telem fake offers the registry. State is kept per scenario ID.
 */
public interface TelemFake {

	/**
	 * The fake's name, used in failure messages.
	 * @return the name
	 */
	String name();

	/**
	 * Fail when the scenario left anything this fake recorded unclaimed.
	 * @param scenarioId the scenario
	 * @throws AssertionError naming every unclaimed datum
	 */
	void throwIfUnownedExist(String scenarioId);

	/**
	 * Forget everything recorded or seeded for the scenario. Other scenarios keep theirs.
	 * @param scenarioId the scenario
	 */
	void cleanup(String scenarioId);

}
