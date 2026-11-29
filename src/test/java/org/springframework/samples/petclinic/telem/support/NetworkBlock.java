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

import java.io.IOException;
import java.net.Proxy;
import java.net.ProxySelector;
import java.net.SocketAddress;
import java.net.URI;
import java.util.List;

/**
 * Refuses every outbound connection made through the default {@link ProxySelector} while
 * a Telem run is active: {@code HttpURLConnection}, {@code java.net.Socket} and the
 * clients built on them consult it before they connect.
 * <p>
 * Residual: a client that skips the default proxy selector (a raw {@code SocketChannel},
 * a JDK {@code HttpClient} built with {@code Proxy.NO_PROXY}) is not caught. See
 * {@code src/test/telem/WRITING-FAKES.md}.
 */
public final class NetworkBlock extends ProxySelector {

	/** Every refusal starts with this. */
	public static final String MESSAGE = "TELEM NETWORK BLOCK";

	private static ProxySelector previous;

	private static boolean installed;

	private NetworkBlock() {
	}

	/**
	 * Install the block, keeping the previous selector. Calling it twice is harmless.
	 */
	public static synchronized void install() {
		if (installed) {
			return;
		}
		previous = ProxySelector.getDefault();
		ProxySelector.setDefault(new NetworkBlock());
		installed = true;
	}

	/**
	 * Put the previous selector back.
	 */
	public static synchronized void uninstall() {
		if (!installed) {
			return;
		}
		ProxySelector.setDefault(previous);
		previous = null;
		installed = false;
	}

	@Override
	public List<Proxy> select(URI uri) {
		throw new IllegalStateException(MESSAGE + ": the code under test tried to reach " + uri
				+ ". A Telem scenario fakes every outbound port. Add a fake for this client.");
	}

	@Override
	public void connectFailed(URI uri, SocketAddress sa, IOException ioe) {
		// Nothing connects, so nothing fails to.
	}

}
