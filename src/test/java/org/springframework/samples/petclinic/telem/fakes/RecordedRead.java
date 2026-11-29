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
 * One read a fake answered. Immutable, so a claim can hand out the record itself.
 *
 * @param destination the store that was read, for example {@code owners}
 * @param operation the repository method, for example {@code findById}
 * @param key the key that was asked for
 * @param outcome what the store answered
 */
public record RecordedRead(String destination, String operation, Object key, Outcome outcome) {

	/** What a read answered. */
	public enum Outcome {

		/** The store held a record for the key. */
		FOUND,

		/** The store held no record for the key. */
		NOT_FOUND,

		/** The scenario made the read fail. */
		FAILED

	}

	@Override
	public String toString() {
		return "read " + this.destination + "." + this.operation + "(" + this.key + ") -> " + this.outcome;
	}

}
