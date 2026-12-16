package cc.engeld.traktaverage;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

public class AuthTest {
	private static final PrintStream QUIET = new PrintStream(new ByteArrayOutputStream());

	@Rule
	public TemporaryFolder tmp = new TemporaryFolder();

	private HttpServer server;
	private final List<String> requestBodies = new ArrayList<>();
	private final AtomicInteger tokenPolls = new AtomicInteger();
	private int tokenStatusAfterPending = 200;

	@Before
	public void startServer() throws IOException {
		server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
		server.createContext("/oauth/device/code", ex -> reply(ex, 200,
				"{\"device_code\":\"dc\",\"user_code\":\"UC\",\"verification_url\":\"http://x/activate\",\"expires_in\":60,\"interval\":0}"));
		server.createContext("/oauth/device/token", ex -> {
			if (tokenPolls.incrementAndGet() < 2) {
				reply(ex, 400, "");
			} else if (tokenStatusAfterPending == 200) {
				reply(ex, 200, "{\"access_token\":\"AT\",\"refresh_token\":\"RT\",\"expires_in\":604800,\"created_at\":1000}");
			} else {
				reply(ex, tokenStatusAfterPending, "");
			}
		});
		server.createContext("/oauth/token", ex -> reply(ex, 200,
				"{\"access_token\":\"AT2\",\"refresh_token\":\"RT2\",\"expires_in\":604800,\"created_at\":2000}"));
		server.start();
	}

	@After
	public void stopServer() {
		server.stop(0);
	}

	private void reply(HttpExchange ex, int status, String body) throws IOException {
		requestBodies.add(new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
		byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
		ex.sendResponseHeaders(status, bytes.length == 0 ? -1 : bytes.length);
		if (bytes.length > 0) {
			try (OutputStream out = ex.getResponseBody()) {
				out.write(bytes);
			}
		}
		ex.close();
	}

	private TraktOAuth oauth() {
		return new TraktOAuth("http://127.0.0.1:" + server.getAddress().getPort(), "my-client-id", null);
	}

	private Config config() {
		return new Config(tmp.getRoot().toPath().resolve("app.properties"));
	}

	@Test
	public void deviceFlowPollsUntilAuthorizedAndStoresTokensWithoutSecret() throws IOException {
		Config config = config();
		assertTrue(Auth.authenticate(oauth(), config, QUIET));

		assertEquals(2, tokenPolls.get());
		assertEquals("AT", Config.load(config.getFile()).get(Config.ACCESS_TOKEN));
		assertEquals("RT", Config.load(config.getFile()).get(Config.REFRESH_TOKEN));
		assertEquals("605800", Config.load(config.getFile()).get(Config.TOKEN_EXPIRES_AT));
		for (String body : requestBodies) {
			assertTrue(body.contains("my-client-id"));
			assertFalse(body.contains("client_secret"));
		}
	}

	@Test
	public void deniedAuthorizationFails() throws IOException {
		tokenStatusAfterPending = 418;
		assertFalse(Auth.authenticate(oauth(), config(), QUIET));
	}

	@Test
	public void expiredTokenIsRefreshedAndReplaced() throws IOException {
		Config config = config();
		config.set(Config.ACCESS_TOKEN, "old");
		config.set(Config.REFRESH_TOKEN, "oldRT");
		config.set(Config.TOKEN_EXPIRES_AT, "1");
		assertTrue(Auth.authenticate(oauth(), config, QUIET));

		assertEquals(0, tokenPolls.get());
		assertEquals("AT2", config.get(Config.ACCESS_TOKEN));
		assertEquals("RT2", config.get(Config.REFRESH_TOKEN));
		assertTrue(requestBodies.get(0).contains("oldRT"));
	}
}
