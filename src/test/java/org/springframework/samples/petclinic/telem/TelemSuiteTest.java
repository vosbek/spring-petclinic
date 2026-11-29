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

import static io.cucumber.junit.platform.engine.Constants.GLUE_PROPERTY_NAME;
import static io.cucumber.junit.platform.engine.Constants.PARALLEL_EXECUTION_ENABLED_PROPERTY_NAME;
import static io.cucumber.junit.platform.engine.Constants.PLUGIN_PROPERTY_NAME;

import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectClasspathResource;
import org.junit.platform.suite.api.Suite;

/**
 * The Telem flows: every feature under {@code src/test/resources/telem/features}, in
 * parallel. The self-checks under {@code telem/self-checks} are not part of this run;
 * {@link TelemSelfChecksTest} runs them. The class name ends in {@code Test} so Maven
 * Surefire runs it.
 */
@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("telem/features")
@ConfigurationParameter(key = GLUE_PROPERTY_NAME, value = TelemSuiteTest.GLUE)
@ConfigurationParameter(key = PARALLEL_EXECUTION_ENABLED_PROPERTY_NAME, value = "true")
@ConfigurationParameter(key = PLUGIN_PROPERTY_NAME, value = "summary")
public class TelemSuiteTest {

	/** The glue of the flows: the World, the hooks and the steps. */
	static final String GLUE = "org.springframework.samples.petclinic.telem.support,"
			+ "org.springframework.samples.petclinic.telem.steps";

}
