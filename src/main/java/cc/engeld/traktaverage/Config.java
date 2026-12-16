package cc.engeld.traktaverage;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.attribute.PosixFilePermissions;
import java.util.Properties;

/**
 * Configuration lookup: environment variables win over the user-level
 * properties file. Only that file is ever written back (tokens), and never
 * with values that came from the environment.
 */
public class Config {
	public static final String CLIENT_ID = "CLIENT_ID";
	public static final String CLIENT_SECRET = "CLIENT_SECRET";
	public static final String ACCESS_TOKEN = "ACCESS_TOKEN";
	public static final String REFRESH_TOKEN = "REFRESH_TOKEN";
	public static final String TOKEN_EXPIRES_AT = "TOKEN_EXPIRES_AT";

	private static final String ENV_PREFIX = "TRAKT_";

	private final Path file;
	private final Properties fileProps = new Properties();

	public Config(Path file) {
		this.file = file;
	}

	/** -Dapp.properties, then $TRAKT_CONFIG, then ~/.config/traktaverage/app.properties */
	public static Path defaultPath() {
		String path = System.getProperty("app.properties");
		if (path == null || path.isEmpty()) {
			path = System.getenv("TRAKT_CONFIG");
		}
		if (path != null && !path.isEmpty()) {
			return Paths.get(path);
		}
		return Paths.get(System.getProperty("user.home"), ".config", "traktaverage", "app.properties");
	}

	public static Config load(Path file) throws IOException {
		Config config = new Config(file);
		if (Files.exists(file)) {
			try (InputStream in = Files.newInputStream(file)) {
				config.fileProps.load(in);
			}
		}
		return config;
	}

	public Path getFile() {
		return file;
	}

	/** Returns the value, or null if unset or blank. */
	public String get(String key) {
		String value = System.getenv(ENV_PREFIX + key);
		if (value == null || value.trim().isEmpty()) {
			value = fileProps.getProperty(key);
		}
		return value == null || value.trim().isEmpty() ? null : value.trim();
	}

	public String require(String key) {
		String value = get(key);
		if (value == null) {
			throw new IllegalStateException("Missing configuration '" + key + "': set the environment variable "
					+ ENV_PREFIX + key + " or add " + key + "=... to " + file);
		}
		return value;
	}

	public void set(String key, String value) {
		if (value == null) {
			fileProps.remove(key);
		} else {
			fileProps.setProperty(key, value);
		}
	}

	public void save() throws IOException {
		Path parent = file.toAbsolutePath().getParent();
		if (parent != null) {
			Files.createDirectories(parent);
		}
		if (!Files.exists(file)) {
			try {
				Files.createFile(file, java.nio.file.attribute.PosixFilePermissions
						.asFileAttribute(PosixFilePermissions.fromString("rw-------")));
			} catch (UnsupportedOperationException e) {
				Files.createFile(file);
			}
		}
		try (OutputStream out = Files.newOutputStream(file)) {
			fileProps.store(out, null);
		}
	}
}
