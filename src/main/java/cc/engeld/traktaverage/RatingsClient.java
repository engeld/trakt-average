package cc.engeld.traktaverage;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import com.uwetrottmann.trakt5.entities.RatedEpisode;
import com.uwetrottmann.trakt5.entities.RatedSeason;
import com.uwetrottmann.trakt5.entities.RatedShow;
import com.uwetrottmann.trakt5.entities.Season;
import com.uwetrottmann.trakt5.entities.UserSlug;
import com.uwetrottmann.trakt5.enums.Extended;
import com.uwetrottmann.trakt5.enums.RatingsFilter;
import com.uwetrottmann.trakt5.services.Seasons;
import com.uwetrottmann.trakt5.services.Users;

import com.uwetrottmann.trakt5.TraktV2;

import retrofit2.Call;
import retrofit2.Response;

/** Fetches the current user's ratings from Trakt; every failure is reported as an IOException. */
public class RatingsClient {
	static final int PAGE_SIZE = 1000;

	private final Users users;
	private final Seasons seasons;

	public RatingsClient(Users users, Seasons seasons) {
		this.users = users;
		this.seasons = seasons;
	}

	/** season number -> total number of episodes, for every season of the show. */
	public Map<Integer, Integer> episodeCounts(int showId) throws IOException {
		Response<List<Season>> response = seasons.summary(String.valueOf(showId), Extended.FULL).execute();
		Map<Integer, Integer> counts = new HashMap<>();
		for (Season season : unwrap("seasons of show " + showId, response)) {
			if (season.number != null && season.episode_count != null) {
				counts.put(season.number, season.episode_count);
			}
		}
		return counts;
	}

	public List<RatedEpisode> episodes() throws IOException {
		return allPages("rated episodes", () -> users.ratingsEpisodes(UserSlug.ME, RatingsFilter.ALL, Extended.FULL));
	}

	public List<RatedSeason> seasons() throws IOException {
		return allPages("rated seasons", () -> users.ratingsSeasons(UserSlug.ME, RatingsFilter.ALL, Extended.FULL));
	}

	public List<RatedShow> shows() throws IOException {
		return allPages("rated shows", () -> users.ratingsShows(UserSlug.ME, RatingsFilter.ALL, Extended.FULL));
	}

	/**
	 * Fetches page after page until Trakt's page count is reached. Needs the {@link PageInterceptor};
	 * without it (or if Trakt sends no paging headers) the first response is taken as complete.
	 */
	static <T> List<T> allPages(String what, Supplier<Call<List<T>>> request) throws IOException {
		List<T> all = new ArrayList<>();
		try {
			int page = 1;
			Integer pageCount;
			do {
				PageInterceptor.request(page, PAGE_SIZE);
				Response<List<T>> response = request.get().execute();
				all.addAll(unwrap(what, response));
				pageCount = TraktV2.getPageCount(response);
			} while (pageCount != null && page++ < pageCount);
		} finally {
			PageInterceptor.request(0, 0);
		}
		return all;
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
