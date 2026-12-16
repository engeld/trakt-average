package cc.engeld.traktaverage;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

/** Writes season ratings to Trakt (POST /sync/ratings). */
public class RatingsWriter {
	public static final String DEFAULT_BASE_URL = "https://api.trakt.tv";
	private static final int BATCH = 100;

	private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(15)).build();
	private final Gson gson = new Gson();
	private final String baseUrl;
	private final String clientId;
	private final String accessToken;

	public RatingsWriter(String baseUrl, String clientId, String accessToken) {
		this.baseUrl = baseUrl;
		this.clientId = clientId;
		this.accessToken = accessToken;
	}

	/** Returns the number of seasons Trakt reports as rated. */
	public int writeSeasons(List<SeasonSync.Update> updates) throws IOException {
		int written = 0;
		for (int from = 0; from < updates.size(); from += BATCH) {
			written += post(updates.subList(from, Math.min(updates.size(), from + BATCH)));
		}
		return written;
	}

	private int post(List<SeasonSync.Update> batch) throws IOException {
		// group by show: {"shows":[{"ids":{"trakt":1},"seasons":[{"number":1,"rating":8}]}]}
		Map<Integer, Map<String, Object>> shows = new LinkedHashMap<>();
		for (SeasonSync.Update u : batch) {
			Map<String, Object> show = shows.computeIfAbsent(u.showId, id -> {
				Map<String, Object> s = new LinkedHashMap<>();
				s.put("ids", Map.of("trakt", id));
				s.put("seasons", new ArrayList<Map<String, Integer>>());
				return s;
			});
			@SuppressWarnings("unchecked")
			List<Map<String, Integer>> seasons = (List<Map<String, Integer>>) show.get("seasons");
			Map<String, Integer> season = new LinkedHashMap<>();
			season.put("number", u.season);
			season.put("rating", u.rating);
			seasons.add(season);
		}
		String body = gson.toJson(Map.of("shows", new ArrayList<>(shows.values())));

		HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + "/sync/ratings"))
				.timeout(Duration.ofSeconds(60))
				.header("Content-Type", "application/json")
				.header("trakt-api-version", "2")
				.header("trakt-api-key", clientId)
				.header("Authorization", "Bearer " + accessToken)
				.POST(HttpRequest.BodyPublishers.ofString(body)).build();
		HttpResponse<String> response;
		try {
			response = http.send(request, HttpResponse.BodyHandlers.ofString());
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			throw new IOException("Interrupted", e);
		}
		if (response.statusCode() == 401) {
			throw new IOException("Writing ratings failed: not authorized, delete the tokens from the config file to log in again");
		}
		if (response.statusCode() != 201 && response.statusCode() != 200) {
			throw new IOException("Writing ratings failed with HTTP " + response.statusCode());
		}
		JsonObject added = gson.fromJson(response.body(), JsonObject.class).getAsJsonObject("added");
		return added == null || !added.has("seasons") ? 0 : added.get("seasons").getAsInt();
	}
}
