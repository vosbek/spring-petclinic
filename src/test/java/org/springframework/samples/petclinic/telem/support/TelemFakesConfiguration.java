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

import java.util.List;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.samples.petclinic.owner.OwnerRepository;
import org.springframework.samples.petclinic.telem.fakes.FakeClock;
import org.springframework.samples.petclinic.telem.fakes.FakeOwnerRepository;
import org.springframework.samples.petclinic.telem.fakes.FakeRegistry;

/**
 * The fakes, as the beans the owner page is given in place of the real ports.
 */
@TestConfiguration(proxyBeanMethods = false)
public class TelemFakesConfiguration {

	@Bean
	FakeOwnerRepository fakeOwnerRepository() {
		return new FakeOwnerRepository();
	}

	@Bean
	@Primary
	OwnerRepository ownerRepository(FakeOwnerRepository fake) {
		return fake.repository();
	}

	@Bean
	@Primary
	FakeClock fakeClock() {
		return new FakeClock();
	}

	@Bean
	FakeRegistry telemFakeRegistry(FakeOwnerRepository owners, FakeClock clock) {
		return new FakeRegistry(List.of(owners, clock));
	}

}
