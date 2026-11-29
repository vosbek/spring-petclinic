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

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import io.cucumber.plugin.ConcurrentEventListener;
import io.cucumber.plugin.event.EventPublisher;
import io.cucumber.plugin.event.Status;
import io.cucumber.plugin.event.TestCaseFinished;
import io.cucumber.plugin.event.TestStepFinished;

/**
 * A Cucumber plugin that records why each step of a self-check run failed, for
 * {@link TelemSelfChecksTest}. Cucumber creates it by class name, so its records are
 * static; the test resets them before each run.
 */
public class SelfCheckRecorder implements ConcurrentEventListener {

	private static final List<String> FAILURES = new ArrayList<>();

	private static final AtomicInteger SCENARIOS = new AtomicInteger();

	static synchronized void reset() {
		FAILURES.clear();
		SCENARIOS.set(0);
	}

	/**
	 * Every failed step and hook of the last run, in order, each with its causes.
	 * @return the failures
	 */
	static synchronized List<String> failures() {
		return List.copyOf(FAILURES);
	}

	static int scenarios() {
		return SCENARIOS.get();
	}

	@Override
	public void setEventPublisher(EventPublisher publisher) {
		publisher.registerHandlerFor(TestStepFinished.class, this::stepFinished);
		publisher.registerHandlerFor(TestCaseFinished.class, event -> SCENARIOS.incrementAndGet());
	}

	private void stepFinished(TestStepFinished event) {
		if (event.getResult().getStatus() != Status.FAILED) {
			return;
		}
		StringBuilder text = new StringBuilder();
		for (Throwable t = event.getResult().getError(); t != null; t = t.getCause()) {
			text.append(t.getClass().getName()).append(": ").append(t.getMessage()).append('\n');
			if (t.getCause() == t) {
				break;
			}
		}
		synchronized (SelfCheckRecorder.class) {
			FAILURES.add(text.toString());
		}
	}

}
