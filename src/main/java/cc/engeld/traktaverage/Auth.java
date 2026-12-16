package cc.engeld.traktaverage;

import java.io.IOException;
import java.io.PrintStream;

import com.uwetrottmann.trakt5.entities.AccessToken;
import com.uwetrottmann.trakt5.entities.DeviceCode;

import cc.engeld.traktaverage.TraktOAuth.Result;

/** OAuth handling: reuse a valid token, refresh an expired one, else run the device flow. */
public class Auth {
	private static final long EXPIRY_MARGIN_SECONDS = 24 * 3600;
	private static final int DEFAULT_INTERVAL_SECONDS = 5;

	private Auth() {
	}

	/** Makes sure the config holds a usable access token; returns false if none could be obtained. */
	public static boolean authenticate(TraktOAuth oauth, Config config) throws IOException {
		return authenticate(oauth, config, System.err);
	}

	/** Prompts and errors are written to {@code err}, keeping stdout free for the report. */
	public static boolean authenticate(TraktOAuth oauth, Config config, PrintStream err) throws IOException {
		String accessToken = config.get(Config.ACCESS_TOKEN);
		if (accessToken != null && !isExpired(config, System.currentTimeMillis() / 1000)) {
			return true;
		}

		String refreshToken = config.get(Config.REFRESH_TOKEN);
		if (refreshToken != null) {
			Result<AccessToken> response = oauth.refresh(refreshToken);
			if (response.isSuccessful()) {
				store(config, response.body);
				return true;
			}
			err.println("Refreshing the access token failed (HTTP " + response.code
					+ "), starting a new login.");
		}

		return deviceFlow(oauth, config, err);
	}

	static boolean isExpired(Config config, long nowSeconds) {
		String expiresAt = config.get(Config.TOKEN_EXPIRES_AT);
		if (expiresAt == null) {
			return false; // legacy token without expiry info: try it
		}
		try {
			return nowSeconds >= Long.parseLong(expiresAt) - EXPIRY_MARGIN_SECONDS;
		} catch (NumberFormatException e) {
			return true;
		}
	}

	private static boolean deviceFlow(TraktOAuth oauth, Config config, PrintStream err) throws IOException {
		Result<DeviceCode> codeResponse = oauth.generateDeviceCode();
		DeviceCode code = codeResponse.body;
		if (!codeResponse.isSuccessful()) {
			err.println("Could not request a device code (HTTP " + codeResponse.code + ").");
			return false;
		}

		err.println("Open " + code.verification_url + " and enter the code: " + code.user_code);
		err.println("Waiting for authorization...");

		int interval = code.interval != null ? code.interval : DEFAULT_INTERVAL_SECONDS;
		long deadline = System.currentTimeMillis() + (code.expires_in != null ? code.expires_in : 600) * 1000L;

		while (System.currentTimeMillis() < deadline) {
			try {
				Thread.sleep(interval * 1000L);
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
				return false;
			}

			Result<AccessToken> response = oauth.exchangeDeviceCode(code.device_code);
			if (response.isSuccessful()) {
				store(config, response.body);
				return true;
			}

			switch (response.code) {
			case 400: // pending
				break;
			case 429: // polling too fast
				interval += DEFAULT_INTERVAL_SECONDS;
				break;
			case 404:
			case 409:
			case 410:
			case 418:
				err.println("Authorization failed (HTTP " + response.code
						+ "): code invalid, already used, expired or denied.");
				return false;
			default:
				err.println("Unexpected response while waiting for authorization: HTTP " + response.code);
				return false;
			}
		}

		err.println("The device code expired before it was authorized.");
		return false;
	}

	private static void store(Config config, AccessToken token) throws IOException {
		config.set(Config.ACCESS_TOKEN, token.access_token);
		config.set(Config.REFRESH_TOKEN, token.refresh_token);
		if (token.created_at != null && token.expires_in != null) {
			config.set(Config.TOKEN_EXPIRES_AT, String.valueOf((long) token.created_at + token.expires_in));
		} else {
			config.set(Config.TOKEN_EXPIRES_AT, null);
		}
		config.save();
	}
}
