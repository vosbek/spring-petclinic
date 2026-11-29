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

import org.springframework.core.type.classreading.MetadataReader;
import org.springframework.core.type.classreading.MetadataReaderFactory;
import org.springframework.core.type.filter.TypeFilter;
import org.springframework.stereotype.Controller;

/**
 * Excludes every controller except {@code OwnerController} from the Telem slice.
 * <p>
 * {@code OwnerController} is package-private, so
 * {@code @WebMvcTest(OwnerController.class)} cannot name it from the {@code telem}
 * package. This filter gives the same slice: {@code @WebMvcTest} keeps its default
 * filters, and every other controller is left out.
 */
public class OtherControllersFilter implements TypeFilter {

	static final String OWNER_CONTROLLER = "org.springframework.samples.petclinic.owner.OwnerController";

	@Override
	public boolean match(MetadataReader metadataReader, MetadataReaderFactory metadataReaderFactory) {
		var metadata = metadataReader.getAnnotationMetadata();
		return metadata.isAnnotated(Controller.class.getName()) && !OWNER_CONTROLLER.equals(metadata.getClassName());
	}

}
