package cc.engeld.traktaverage;

import static org.junit.Assert.assertTrue;

import java.nio.file.Paths;
import java.time.Instant;

import org.junit.Test;

import com.uwetrottmann.trakt5.entities.Settings;
import com.uwetrottmann.trakt5.entities.User;

public class AccountCheckTest {
	private static Settings settings(String username, String name, boolean vip) {
		Settings settings = new Settings();
		settings.user = new User();
		settings.user.username = username;
		settings.user.name = name;
		settings.user.vip = vip;
		return settings;
	}

	@Test
	public void showsAccountAndRemainingTokenLifetime() {
		Instant now = Instant.parse("2026-12-16T00:00:00Z");
		String expires = String.valueOf(now.plusSeconds(3 * 86400 + 60).getEpochSecond());
		String text = AccountCheck.describe(Paths.get("/tmp/app.properties"), settings("dana", "Dana", true), expires, now);
		assertTrue(text, text.contains("/tmp/app.properties"));
		assertTrue(text, text.contains("dana (Dana), VIP"));
		assertTrue(text, text.contains("valid for 3 more day(s)"));
	}

	@Test
	public void handlesExpiredAndMissingExpiry() {
		Instant now = Instant.parse("2026-12-16T00:00:00Z");
		String expired = String.valueOf(now.minusSeconds(86400 * 2).getEpochSecond());
		assertTrue(AccountCheck.describe(Paths.get("x"), settings("dana", null, false), expired, now).contains("expired"));
		assertTrue(AccountCheck.describe(Paths.get("x"), settings("dana", null, false), null, now).contains("expiry unknown"));
	}
}
