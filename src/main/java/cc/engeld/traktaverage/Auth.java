package cc.engeld.traktaverage;

import java.io.IOException;

import com.uwetrottmann.trakt5.TraktV2;
import com.uwetrottmann.trakt5.entities.AccessToken;
import com.uwetrottmann.trakt5.entities.DeviceCode;

import retrofit2.Response;

/** OAuth handling: reuse a valid token, refresh an expired one, else run the device flow. */
public class Auth {
	private static final long EXPIRY_MARGIN_SECONDS = 24 * 3600;
	private static final int DEFAULT_INTERVAL_SECONDS = 5;

	private Auth() {
	}

	/** Makes sure {@code trakt} has a usable access token; returns false if none could be obtained. */
	public static boolean authenticate(TraktV2 trakt, Config config) throws IOException {
		String accessToken = config.get(Config.ACCESS_TOKEN);
		if (accessToken != null && !isExpired(config, System.currentTimeMillis() / 1000)) {
			trakt.accessToken(accessToken);
			return true;
		}

		String refreshToken = config.get(Config.REFRESH_TOKEN);
		if (refreshToken != null) {
			Response<AccessToken> response = trakt.refreshAccessToken(refreshToken);
			if (response.isSuccessful() && response.body() != null) {
				store(trakt, config, response.body());
				return true;
			}
			System.err.println("Refreshing the access token failed (HTTP " + response.code()
					+ "), starting a new login.");
		}

		return deviceFlow(trakt, config);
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

	private static boolean deviceFlow(TraktV2 trakt, Config config) throws IOException {
		Response<DeviceCode> codeResponse = trakt.generateDeviceCode();
		DeviceCode code = codeResponse.body();
		if (!codeResponse.isSuccessful() || code == null) {
			System.err.println("Could not request a device code (HTTP " + codeResponse.code() + ").");
			return false;
		}

		System.out.println("Open " + code.verification_url + " and enter the code: " + code.user_code);
		System.out.println("Waiting for authorization...");

		int interval = code.interval != null ? code.interval : DEFAULT_INTERVAL_SECONDS;
		long deadline = System.currentTimeMillis() + (code.expires_in != null ? code.expires_in : 600) * 1000L;

		while (System.currentTimeMillis() < deadline) {
			try {
				Thread.sleep(interval * 1000L);
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
				return false;
			}

			Response<AccessToken> response = trakt.exchangeDeviceCodeForAccessToken(code.device_code);
			if (response.isSuccessful() && response.body() != null) {
				store(trakt, config, response.body());
				return true;
			}

			switch (response.code()) {
			case 400: // pending
				break;
			case 429: // polling too fast
				interval += DEFAULT_INTERVAL_SECONDS;
				break;
			case 404:
			case 409:
			case 410:
			case 418:
				System.err.println("Authorization failed (HTTP " + response.code()
						+ "): code invalid, already used, expired or denied.");
				return false;
			default:
				System.err.println("Unexpected response while waiting for authorization: HTTP " + response.code());
				return false;
			}
		}

		System.err.println("The device code expired before it was authorized.");
		return false;
	}

	private static void store(TraktV2 trakt, Config config, AccessToken token) throws IOException {
		trakt.accessToken(token.access_token);
		trakt.refreshToken(token.refresh_token);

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
