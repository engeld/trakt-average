package cc.engeld.traktaverage;

import java.io.IOException;
import java.util.List;

import com.uwetrottmann.trakt5.entities.RatedEpisode;
import com.uwetrottmann.trakt5.entities.RatedSeason;
import com.uwetrottmann.trakt5.entities.RatedShow;
import com.uwetrottmann.trakt5.entities.UserSlug;
import com.uwetrottmann.trakt5.enums.Extended;
import com.uwetrottmann.trakt5.enums.RatingsFilter;
import com.uwetrottmann.trakt5.services.Users;

import retrofit2.Response;

/** Fetches the current user's ratings from Trakt; every failure is reported as an IOException. */
public class RatingsClient {
	private final Users users;

	public RatingsClient(Users users) {
		this.users = users;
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
