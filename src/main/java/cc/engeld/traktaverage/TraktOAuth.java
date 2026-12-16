package cc.engeld.traktaverage;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;

import com.google.gson.Gson;
import com.uwetrottmann.trakt5.entities.AccessToken;
import com.uwetrottmann.trakt5.entities.DeviceCode;

/**
 * Minimal OAuth client for auth.trakt.tv. It only needs the (public) client id;
 * a client secret is sent only if one is configured (legacy apps).
 */
public class TraktOAuth {
	public static final String DEFAULT_BASE_URL = "https://auth.trakt.tv";
	public static final String REDIRECT_URI = "urn:ietf:wg:oauth:2.0:oob";

	/** HTTP status plus the parsed body (null unless the call succeeded). */
	public static class Result<T> {
		public final int code;
		public final T body;

		Result(int code, T body) {
			this.code = code;
			this.body = body;
		}

		public boolean isSuccessful() {
			return code == 200 && body != null;
		}
	}

	private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(15)).build();
	private final Gson gson = new Gson();
	private final String baseUrl;
	private final String clientId;
	private final String clientSecret;

	public TraktOAuth(String baseUrl, String clientId, String clientSecret) {
		this.baseUrl = baseUrl;
		this.clientId = clientId;
		this.clientSecret = clientSecret;
	}

	public Result<DeviceCode> generateDeviceCode() throws IOException {
		return post("/oauth/device/code", DeviceCode.class, params());
	}

	public Result<AccessToken> exchangeDeviceCode(String deviceCode) throws IOException {
		Map<String, String> params = params();
		params.put("code", deviceCode);
		return post("/oauth/device/token", AccessToken.class, params);
	}

	public Result<AccessToken> refresh(String refreshToken) throws IOException {
		Map<String, String> params = params();
		params.put("refresh_token", refreshToken);
		params.put("redirect_uri", REDIRECT_URI);
		params.put("grant_type", "refresh_token");
		return post("/oauth/token", AccessToken.class, params);
	}

	private Map<String, String> params() {
		Map<String, String> params = new LinkedHashMap<>();
		params.put("client_id", clientId);
		if (clientSecret != null) {
			params.put("client_secret", clientSecret);
		}
		return params;
	}

	private <T> Result<T> post(String path, Class<T> type, Map<String, String> params) throws IOException {
		HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + path)).timeout(Duration.ofSeconds(30))
				.header("Content-Type", "application/json").header("User-Agent", "traktaverage/0.0.1")
				.header("trakt-api-version", "2").header("trakt-api-key", clientId)
				.POST(HttpRequest.BodyPublishers.ofString(gson.toJson(params))).build();
		try {
			HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
			T body = null;
			if (response.statusCode() == 200 && !response.body().isEmpty()) {
				body = gson.fromJson(response.body(), type);
			}
			return new Result<>(response.statusCode(), body);
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			throw new IOException("Interrupted", e);
		}
	}
}
