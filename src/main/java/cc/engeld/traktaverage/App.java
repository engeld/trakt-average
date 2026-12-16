package cc.engeld.traktaverage;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.core.config.Configurator;

import com.uwetrottmann.trakt5.TraktV2;
import com.uwetrottmann.trakt5.entities.RatedEpisode;
import com.uwetrottmann.trakt5.entities.RatedSeason;
import com.uwetrottmann.trakt5.entities.RatedShow;
import com.uwetrottmann.trakt5.entities.UserSlug;
import com.uwetrottmann.trakt5.enums.Extended;
import com.uwetrottmann.trakt5.enums.RatingsFilter;
import com.uwetrottmann.trakt5.services.Users;

import retrofit2.Response;

public class App {
	private static final Logger LOG = LogManager.getLogger();

	private static TraktV2 trakt = null;

	public static void setTrakt(TraktV2 trakt) {
		App.trakt = trakt;
	}

	protected static TraktV2 getTrakt() {
		return trakt;
	}

	private static <T> List<T> fetch(String what, Response<List<T>> response) {
		if (response.isSuccessful() && response.body() != null) {
			return response.body();
		}
		if (response.code() == 401) {
			LOG.error("authorization required, supply a valid OAuth access token");
		} else {
			LOG.error("fetching " + what + " failed with response-code " + response.code());
		}
		return null;
	}

	private static void compareRatings(Map<Integer, Map<Integer, List<RatedEpisode>>> ratedEpisodes,
			Map<Integer, Map<Integer, RatedSeason>> ratedSeasons, Map<Integer, RatedShow> ratedShows) {

		for (Entry<Integer, Map<Integer, List<RatedEpisode>>> showEntry : ratedEpisodes.entrySet()) {
			Integer showId = showEntry.getKey();
			Map<Integer, List<RatedEpisode>> seasons = showEntry.getValue();
			String title = seasons.values().iterator().next().get(0).show.title;

			System.out.println("===========================================================================");
			System.out.println("> Show: " + title);
			System.out.println("---------------------------------------------------------------------------");

			List<Integer> showRatings = new ArrayList<Integer>(); // every rated episode of the show
			for (Entry<Integer, List<RatedEpisode>> seasonEntry : seasons.entrySet()) {
				Integer season = seasonEntry.getKey();
				List<RatedEpisode> seasonEpisodes = seasonEntry.getValue();
				System.out.println();
				System.out.println("+++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++");
				System.out.println(">> Season " + season);
				System.out.println("+++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++++");

				List<Integer> seasonRatings = new ArrayList<Integer>();
				for (RatedEpisode episode : seasonEpisodes) {
					seasonRatings.add(episode.rating.value);
					System.out.println("+ Episode '" + episode.episode.title + "' ("
							+ Stats.episodeCode(episode.episode.season, episode.episode.number) + ") was rated "
							+ episode.rating + "/10");
				}

				System.out.println("");
				System.out.println(">> Average season rating is: " + Stats.format(Stats.average(seasonRatings)));
				RatedSeason traktSeason = ratedSeasons == null || !ratedSeasons.containsKey(showId) ? null
						: ratedSeasons.get(showId).get(season);
				if (traktSeason != null) {
					System.out.println("$$ trakt season rating is: " + traktSeason.rating);
				}
				showRatings.addAll(seasonRatings);
			}
			System.out.println("");
			System.out.println("> Average show rating is: " + Stats.format(Stats.average(showRatings)));
			RatedShow traktShow = ratedShows == null ? null : ratedShows.get(showId);
			if (traktShow != null) {
				System.out.println("$ trakt show rating is: " + traktShow.rating);
			}
			System.out.println("");
		}
	}

	public static void main(String[] args) {
		Configurator.setRootLevel(Level.WARN);
		LOG.trace("main(): enter");

		try {
			Config config = Config.load(Config.defaultPath());
			String clientId = config.require(Config.CLIENT_ID);
			// the secret is optional: new Trakt apps don't have one
			TraktOAuth oauth = new TraktOAuth(TraktOAuth.DEFAULT_BASE_URL, clientId, config.get(Config.CLIENT_SECRET));

			if (!Auth.authenticate(oauth, config)) {
				System.exit(1);
			}
			trakt = new TraktV2(clientId);
			trakt.accessToken(config.require(Config.ACCESS_TOKEN));
		} catch (IllegalStateException | IOException e) {
			System.err.println(e.getMessage());
			System.exit(1);
		}

		try {
			Users users = trakt.users();
			List<RatedEpisode> episodes = fetch("rated episodes",
					users.ratingsEpisodes(UserSlug.ME, RatingsFilter.ALL, Extended.FULL).execute());
			List<RatedSeason> seasons = fetch("rated seasons",
					users.ratingsSeasons(UserSlug.ME, RatingsFilter.ALL, Extended.FULL).execute());
			List<RatedShow> shows = fetch("rated shows",
					users.ratingsShows(UserSlug.ME, RatingsFilter.ALL, Extended.FULL).execute());

			if (episodes == null) {
				System.exit(1);
			}
			if (seasons == null || shows == null) {
				System.err.println("Warning: could not load existing season/show ratings, comparison will be incomplete.");
			}

			compareRatings(Grouping.episodesByShowAndSeason(episodes),
					seasons == null ? null : Grouping.seasonsByShowAndNumber(seasons),
					shows == null ? null : Grouping.showsById(shows));
		} catch (IOException e) {
			System.err.println("Request to Trakt failed: " + e.getMessage());
			System.exit(1);
		}
		LOG.trace("main(): leave");
	}

}
