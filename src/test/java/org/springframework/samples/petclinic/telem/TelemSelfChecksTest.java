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
package org.springframework.samples.petclinic.telem;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.File;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

import org.junit.jupiter.api.Test;
import org.springframework.samples.petclinic.telem.fakes.FakeClock;
import org.springframework.samples.petclinic.telem.fakes.FakeRegistry;
import org.springframework.samples.petclinic.telem.support.NetworkBlock;

import io.cucumber.core.cli.Main;

/**
 * The Telem suite proves it can fail (AC-07 of
 * {@code .foundry/changes/CHG-0002/intent.yaml}): each self-check under
 * {@code src/test/resources/telem/self-checks} runs on its own, and this test passes only
 * when every one of them failed, and its first failure names its own reason. If a
 * self-check passes, this test fails. A self-check file without a reason here fails it
 * too.
 */
class TelemSelfChecksTest {

	private static final String SELF_CHECKS = "telem/self-checks";

	private static final String[] GLUE = { "org.springframework.samples.petclinic.telem.support",
			"org.springframework.samples.petclinic.telem.steps",
			"org.springframework.samples.petclinic.telem.selfchecks" };

	/** Each self-check, and the texts its first failure must contain. */
	private static final Map<String, List<String>> REASONS = new LinkedHashMap<>();

	static {
		REASONS.put("unclaimed-read.feature",
				List.of(FakeRegistry.UNOWNED_MESSAGE, "read owners.findById(1) -> FOUND (unclaimed)"));
		REASONS.put("wrong-value.feature", List.of("The pet Leo's details on the page are not what the scenario states",
				"Age, 17 years", "Age, 16 years"));
		REASONS.put("network-call.feature", List.of(NetworkBlock.MESSAGE, "https://example.invalid/telem-self-check"));
		REASONS.put("no-day.feature", List.of("did not set the day", FakeClock.MISSING_GIVEN));
	}

	@Test
	void everySelfCheckHasANamedReason() throws URISyntaxException {
		URL directory = getClass().getClassLoader().getResource(SELF_CHECKS);
		assertThat(directory).as("the self-check directory on the test classpath").isNotNull();
		String[] files = new File(directory.toURI()).list((dir, name) -> name.endsWith(".feature"));
		assertThat(new TreeSet<>(Arrays.asList(files))).as("self-check files, each needing a reason in REASONS")
			.isEqualTo(new TreeSet<>(REASONS.keySet()));
	}

	@Test
	void everySelfCheckFailsForItsOwnReason() {
		List<String> problems = new ArrayList<>();
		for (Map.Entry<String, List<String>> selfCheck : REASONS.entrySet()) {
			String problem = run(selfCheck.getKey(), selfCheck.getValue());
			if (problem != null) {
				problems.add(problem);
			}
		}
		assertThat(problems).as("self-checks that did not fail for their own reason").isEmpty();
	}

	private String run(String file, List<String> reasons) {
		List<String> args = new ArrayList<>();
		for (String glue : GLUE) {
			args.add("--glue");
			args.add(glue);
		}
		args.addAll(List.of("--plugin", SelfCheckRecorder.class.getName(), "--monochrome",
				"classpath:" + SELF_CHECKS + "/" + file));
		SelfCheckRecorder.reset();
		byte status = Main.run(args.toArray(String[]::new), getClass().getClassLoader());
		List<String> failures = SelfCheckRecorder.failures();
		if (SelfCheckRecorder.scenarios() != 1) {
			return file + ": expected exactly one scenario to run, but " + SelfCheckRecorder.scenarios() + " ran";
		}
		if (status == 0 || failures.isEmpty()) {
			return file + ": PASSED, but a self-check must fail. The suite cannot detect what it was written to"
					+ " detect. Reasons expected: " + reasons;
		}
		String first = failures.get(0);
		List<String> missing = reasons.stream().filter(reason -> !first.contains(reason)).toList();
		if (!missing.isEmpty()) {
			return file + ": failed, but not for its own reason. Missing " + missing + " in the first failure:\n"
					+ first;
		}
		return null;
	}

}
