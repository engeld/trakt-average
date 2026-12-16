package cc.engeld.traktaverage;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermissions;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

public class ConfigTest {
	@Rule
	public TemporaryFolder tmp = new TemporaryFolder();

	@Test
	public void missingFileYieldsEmptyConfigAndHelpfulError() throws IOException {
		Path file = tmp.getRoot().toPath().resolve("nope.properties");
		Config config = Config.load(file);
		assertNull(config.get("SOME_UNSET_KEY"));
		try {
			config.require("SOME_UNSET_KEY");
		} catch (IllegalStateException e) {
			assertTrue(e.getMessage().contains("TRAKT_SOME_UNSET_KEY"));
			assertTrue(e.getMessage().contains(file.toString()));
			return;
		}
		throw new AssertionError("expected IllegalStateException");
	}

	@Test
	public void blankValuesCountAsUnset() throws IOException {
		Path file = tmp.newFile("c.properties").toPath();
		Files.write(file, "ACCESS_TOKEN=\n".getBytes());
		assertNull(Config.load(file).get(Config.ACCESS_TOKEN));
	}

	@Test
	public void savePersistsValuesInPrivateFile() throws IOException {
		Path file = tmp.getRoot().toPath().resolve("sub/dir/app.properties");
		Config config = new Config(file);
		config.set(Config.ACCESS_TOKEN, "abc");
		config.save();

		assertEquals("abc", Config.load(file).get(Config.ACCESS_TOKEN));
		if (Files.getFileStore(file).supportsFileAttributeView("posix")) {
			assertEquals("rw-------", PosixFilePermissions.toString(Files.getPosixFilePermissions(file)));
		}
	}

	@Test
	public void tokenExpiry() {
		Config config = new Config(tmp.getRoot().toPath().resolve("x"));
		assertFalse(Auth.isExpired(config, 1000)); // no expiry known
		config.set(Config.TOKEN_EXPIRES_AT, "1000000");
		assertFalse(Auth.isExpired(config, 500000));
		assertTrue(Auth.isExpired(config, 1000000 - 3600)); // inside the safety margin
		assertTrue(Auth.isExpired(config, 2000000));
	}
}
