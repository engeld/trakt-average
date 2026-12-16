package cc.engeld.traktaverage;

import java.io.IOException;
import java.util.List;

import com.uwetrottmann.trakt5.TraktV2;
import com.uwetrottmann.trakt5.entities.RatedSeason;
import com.uwetrottmann.trakt5.entities.RatedShow;

/**
 * Entry point. The report goes to stdout; prompts, warnings and errors go to
 * stderr so that the output can be piped (e.g. {@code --format json}).
 */
public class App {
	public static void main(String[] args) {
		Options options;
		try {
			options = Options.parse(args);
		} catch (IllegalArgumentException e) {
			System.err.println(e.getMessage());
			System.err.println(Options.USAGE);
			System.exit(2);
			return;
		}
		if (options.help) {
			System.out.println(Options.USAGE);
			return;
		}

		try {
			Config config = Config.load(Config.defaultPath());
			String clientId = config.require(Config.CLIENT_ID);
			// the secret is optional: new Trakt apps don't have one
			TraktOAuth oauth = new TraktOAuth(TraktOAuth.DEFAULT_BASE_URL, clientId, config.get(Config.CLIENT_SECRET));
			if (!Auth.authenticate(oauth, config)) {
				System.exit(1);
			}

			TraktV2 trakt = new TraktV2(clientId);
			trakt.accessToken(config.require(Config.ACCESS_TOKEN));
			RatingsClient ratings = new RatingsClient(trakt.users());

			List<ShowSummary> summaries = Summaries.build(
					Grouping.episodesByShowAndSeason(ratings.episodes()), loadSeasons(ratings), loadShows(ratings));
			System.out.print(options.formatter().format(summaries));
		} catch (IllegalStateException | IOException e) {
			System.err.println(e.getMessage());
			System.exit(1);
		}
	}

	private static java.util.Map<Integer, java.util.Map<Integer, RatedSeason>> loadSeasons(RatingsClient ratings) {
		try {
			return Grouping.seasonsByShowAndNumber(ratings.seasons());
		} catch (IOException e) {
			System.err.println("Warning: " + e.getMessage() + "; Trakt season ratings are missing from the report.");
			return null;
		}
	}

	private static java.util.Map<Integer, RatedShow> loadShows(RatingsClient ratings) {
		try {
			return Grouping.showsById(ratings.shows());
		} catch (IOException e) {
			System.err.println("Warning: " + e.getMessage() + "; Trakt show ratings are missing from the report.");
			return null;
		}
	}
}
