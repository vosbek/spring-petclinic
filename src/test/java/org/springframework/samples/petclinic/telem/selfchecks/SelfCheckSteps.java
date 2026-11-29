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
package org.springframework.samples.petclinic.telem.selfchecks;

import java.io.IOException;
import java.net.URI;
import java.net.URLConnection;

import io.cucumber.java.en.When;

/**
 * Steps used only by the self-checks under {@code telem/self-checks}. This package is not
 * glue of {@code TelemSuiteTest}, so no flow can use these steps.
 */
public class SelfCheckSteps {

	@When("the code under test connects to {string}")
	public void connectsTo(String url) throws IOException {
		URLConnection connection = URI.create(url).toURL().openConnection();
		connection.setConnectTimeout(1000);
		connection.connect();
	}

}
