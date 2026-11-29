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

import org.springframework.beans.factory.annotation.Autowired;

import io.cucumber.java.After;
import io.cucumber.java.AfterAll;
import io.cucumber.java.Before;
import io.cucumber.java.BeforeAll;
import io.cucumber.java.Scenario;

/**
 * The hooks of every Telem run: the network block for the run, a scenario ID for each
 * scenario, and one {@code @After} hook that claims the declared defaults, then runs the
 * registry-wide unowned check, then cleans up every fake.
 */
public class TelemHooks {

	@Autowired
	private TelemWorld world;

	@BeforeAll
	public static void blockNetwork() {
		NetworkBlock.install();
	}

	@AfterAll
	public static void unblockNetwork() {
		NetworkBlock.uninstall();
	}

	@Before(order = 0)
	public void startScenario() {
		this.world.beginScenario();
	}

	/**
	 * Defaults, then the unowned check, then cleanup. When a step already failed, only
	 * the cleanup runs, so the step's own failure is the one reported.
	 * @param scenario the scenario that ends
	 */
	@After
	public void finishScenario(Scenario scenario) {
		this.world.finishScenario(scenario.isFailed());
	}

}
