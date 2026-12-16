package cc.engeld.traktaverage;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.uwetrottmann.trakt5.entities.RatedEpisode;
import com.uwetrottmann.trakt5.entities.RatedSeason;
import com.uwetrottmann.trakt5.entities.RatedShow;
import com.uwetrottmann.trakt5.entities.Season;
import com.uwetrottmann.trakt5.entities.UserSlug;
import com.uwetrottmann.trakt5.enums.Extended;
import com.uwetrottmann.trakt5.enums.RatingsFilter;
import com.uwetrottmann.trakt5.services.Seasons;
import com.uwetrottmann.trakt5.services.Users;

import retrofit2.Response;

/** Fetches the current user's ratings from Trakt; every failure is reported as an IOException. */
public class RatingsClient {
	private final Users users;
	private final Seasons seasons;

	public RatingsClient(Users users, Seasons seasons) {
		this.users = users;
		this.seasons = seasons;
	}

	/** season number -> total number of episodes, for every season of the show. */
	public Map<Integer, Integer> episodeCounts(int showId) throws IOException {
		Response<List<Season>> response = seasons.summary(String.valueOf(showId), Extended.FULL).execute();
		if (response.code() == 429) { // rate limited: wait as told, once
			sleep(retryAfterSeconds(response));
			response = seasons.summary(String.valueOf(showId), Extended.FULL).execute();
		}
		Map<Integer, Integer> counts = new HashMap<>();
		for (Season season : unwrap("seasons of show " + showId, response)) {
			if (season.number != null && season.episode_count != null) {
				counts.put(season.number, season.episode_count);
			}
		}
		return counts;
	}

	private static int retryAfterSeconds(Response<?> response) {
		try {
			return Math.min(60, Math.max(1, Integer.parseInt(response.headers().get("Retry-After"))));
		} catch (NumberFormatException e) {
			return 5;
		}
	}

	private static void sleep(int seconds) throws IOException {
		try {
			Thread.sleep(seconds * 1000L);
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			throw new IOException("Interrupted", e);
		}
	}

	public List<RatedEpisode> episodes() throws IOException {
		return unwrap("rated episodes", users.ratingsEpisodes(UserSlug.ME, RatingsFilter.ALL, Extended.FULL).execute());
	}

	public List<RatedSeason> seasons() throws IOException {
		return unwrap("rated seasons", users.ratingsSeasons(UserSlug.ME, RatingsFilter.ALL, Extended.FULL).execute());
	}

	public List<RatedShow> shows() throws IOException {
		return unwrap("rated shows", users.ratingsShows(UserSlug.ME, RatingsFilter.ALL, Extended.FULL).execute());
	}

	private static <T> List<T> unwrap(String what, Response<List<T>> response) throws IOException {
		if (response.isSuccessful() && response.body() != null) {
			return response.body();
		}
		if (response.code() == 401) {
			throw new IOException("Fetching " + what + " failed: not authorized, delete the tokens from the config file to log in again");
		}
		throw new IOException("Fetching " + what + " failed with HTTP " + response.code());
	}
}
