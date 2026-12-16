package cc.engeld.traktaverage;

import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;

import com.uwetrottmann.trakt5.entities.Settings;

/** Text for {@code --check}: which config is used and which Trakt account the tokens belong to. */
public final class AccountCheck {
	private AccountCheck() {
	}

	public static String describe(Path configFile, Settings settings, String tokenExpiresAt, Instant now) {
		StringBuilder out = new StringBuilder();
		out.append("Config file:  ").append(configFile).append('\n');
		String username = settings.user == null || settings.user.username == null ? "unknown" : settings.user.username;
		String name = settings.user == null || settings.user.name == null || settings.user.name.isBlank() ? ""
				: " (" + settings.user.name + ")";
		boolean vip = settings.user != null && Boolean.TRUE.equals(settings.user.vip);
		out.append("Signed in as: ").append(username).append(name).append(vip ? ", VIP" : "").append('\n');
		out.append("Token:        ").append(expiry(tokenExpiresAt, now)).append('\n');
		return out.toString();
	}

	private static String expiry(String expiresAt, Instant now) {
		try {
			Instant expires = Instant.ofEpochSecond(Long.parseLong(expiresAt.trim()));
			long days = Duration.between(now, expires).toDays();
			return days < 0 ? "expired, it is refreshed on the next run" : "valid for " + days + " more day(s) (until " + expires + ")";
		} catch (NumberFormatException | NullPointerException e) {
			return "expiry unknown";
		}
	}
}
