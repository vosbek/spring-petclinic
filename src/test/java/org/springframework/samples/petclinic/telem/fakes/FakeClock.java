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

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.samples.petclinic.telem.support.ScenarioContext;

/**
 * The clock the owner page reads today's date from, one instant per scenario.
 * <p>
 * A scenario sets the day; the clock then reads noon of that day in UTC, so no time zone
 * boundary is near. A read in a scenario that set no day throws, naming the missing
 * Given. The clock records nothing, so it has nothing to claim.
 */
public final class FakeClock extends Clock implements TelemFake {

	/** The Given a scenario needs before the page reads the clock. */
	public static final String MISSING_GIVEN = "Given the day is <yyyy-MM-dd>";

	private static final ZoneId ZONE = ZoneOffset.UTC;

	private final Map<String, ZonedDateTime> nowByScenario = new ConcurrentHashMap<>();

	/**
	 * Set the scenario's day.
	 * @param scenarioId the scenario
	 * @param day the day the page treats as today
	 */
	public void setDay(String scenarioId, LocalDate day) {
		this.nowByScenario.put(scenarioId, day.atTime(LocalTime.NOON).atZone(ZONE));
	}

	@Override
	public ZoneId getZone() {
		return now().getZone();
	}

	@Override
	public Clock withZone(ZoneId zone) {
		return Clock.fixed(instant(), zone);
	}

	@Override
	public Instant instant() {
		return now().toInstant();
	}

	private ZonedDateTime now() {
		String scenarioId = ScenarioContext.currentScenarioId();
		ZonedDateTime now = this.nowByScenario.get(scenarioId);
		if (now == null) {
			throw new IllegalStateException("TELEM FakeClock: the code asked for the time, but scenario " + scenarioId
					+ " did not set the day. Add '" + MISSING_GIVEN + "' to the scenario or its Background.");
		}
		return now;
	}

	@Override
	public String name() {
		return "FakeClock";
	}

	@Override
	public void throwIfUnownedExist(String scenarioId) {
		// The clock is an input the scenario sets; it records nothing to claim.
	}

	@Override
	public void cleanup(String scenarioId) {
		this.nowByScenario.remove(scenarioId);
	}

	@Override
	public boolean equals(Object obj) {
		return this == obj;
	}

	@Override
	public int hashCode() {
		return System.identityHashCode(this);
	}

	@Override
	public String toString() {
		return "FakeClock (per Telem scenario)";
	}

}
