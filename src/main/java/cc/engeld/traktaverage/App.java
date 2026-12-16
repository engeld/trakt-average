package cc.engeld.traktaverage;

import java.io.IOException;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import com.uwetrottmann.trakt5.TraktV2;
import com.uwetrottmann.trakt5.entities.RatedEpisode;
import com.uwetrottmann.trakt5.entities.RatedSeason;
import com.uwetrottmann.trakt5.entities.RatedShow;
import com.uwetrottmann.trakt5.entities.Settings;

import retrofit2.Response;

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

			TraktV2 trakt = new TraktClient(clientId);
			trakt.accessToken(config.require(Config.ACCESS_TOKEN));
			if (options.check) {
				check(trakt, config);
				return;
			}
			RatingsClient ratings = new RatingsClient(trakt.users(), trakt.seasons());

			Map<Integer, Map<Integer, List<RatedEpisode>>> episodes = Grouping
					.filterByTitle(Grouping.episodesByShowAndSeason(ratings.episodes()), options.show);
			if (episodes.isEmpty() && options.show != null) {
				System.err.println("No rated show matches '" + options.show + "'.");
				System.exit(1);
			}
			List<ShowSummary> summaries = Summaries.build(episodes, loadSeasons(ratings), loadShows(ratings),
					loadEpisodeCounts(ratings, episodes.keySet()));
			System.out.print(options.formatter().format(summaries));
			if (options.syncSeasons || options.syncShows) {
				syncRatings(options, clientId, config.require(Config.ACCESS_TOKEN), summaries);
			}
		} catch (IllegalStateException | IOException e) {
			System.err.println(e.getMessage());
			System.exit(1);
		}
	}

	private static void check(TraktV2 trakt, Config config) throws IOException {
		Response<Settings> response = trakt.users().settings().execute();
		if (!response.isSuccessful() || response.body() == null) {
			throw new IOException("Login check failed with HTTP " + response.code()
					+ (response.code() == 401 ? ": delete the tokens from the config file to log in again" : ""));
		}
		System.out.print(AccountCheck.describe(Config.defaultPath(), response.body(), config.get(Config.TOKEN_EXPIRES_AT),
				Instant.now()));
	}

	private static void syncRatings(Options options, String clientId, String accessToken, List<ShowSummary> summaries)
			throws IOException {
		List<SeasonSync.Update> seasonUpdates = options.syncSeasons ? SeasonSync.plan(summaries, options.minComplete) : List.of();
		List<ShowSync.Update> showUpdates = options.syncShows ? ShowSync.plan(summaries, options.minComplete) : List.of();
		if (seasonUpdates.isEmpty() && showUpdates.isEmpty()) {
			System.err.println("No ratings to update (only seasons and shows that are rated completely enough are considered, see --min-complete).");
			return;
		}
		System.err.print(SeasonSync.describe(seasonUpdates));
		System.err.print(ShowSync.describe(showUpdates));
		int total = seasonUpdates.size() + showUpdates.size();
		if (!options.apply) {
			System.err.println(total + " rating(s) would change. Run again with --apply to write them to Trakt.");
			return;
		}
		RatingsWriter writer = new RatingsWriter(RatingsWriter.DEFAULT_BASE_URL, clientId, accessToken);
		int written = 0;
		if (!seasonUpdates.isEmpty()) {
			written += writer.writeSeasons(seasonUpdates);
		}
		if (!showUpdates.isEmpty()) {
			written += writer.writeShows(showUpdates);
		}
		System.err.println("Updated " + written + " of " + total + " rating(s) on Trakt.");
	}

	private static Map<Integer, Map<Integer, RatedSeason>> loadSeasons(RatingsClient ratings) {
		try {
			return Grouping.seasonsByShowAndNumber(ratings.seasons());
		} catch (IOException e) {
			System.err.println("Warning: " + e.getMessage() + "; Trakt season ratings are missing from the report.");
			return null;
		}
	}

	private static Map<Integer, RatedShow> loadShows(RatingsClient ratings) {
		try {
			return Grouping.showsById(ratings.shows());
		} catch (IOException e) {
			System.err.println("Warning: " + e.getMessage() + "; Trakt show ratings are missing from the report.");
			return null;
		}
	}

	/** Total episodes per season of every show; shows that fail to load are left out. */
	private static Map<Integer, Map<Integer, Integer>> loadEpisodeCounts(RatingsClient ratings, Set<Integer> showIds) {
		Map<Integer, Map<Integer, Integer>> counts = new ConcurrentHashMap<>();
		Progress progress = new Progress(System.err, Progress.isInteractive(), "Loading season details", showIds.size());
		AtomicInteger failed = new AtomicInteger();
		ExecutorService pool = Executors.newFixedThreadPool(4);
		for (Integer showId : showIds) {
			pool.execute(() -> {
				try {
					counts.put(showId, ratings.episodeCounts(showId));
				} catch (IOException e) {
					failed.incrementAndGet();
				}
				progress.tick();
			});
		}
		pool.shutdown();
		try {
			pool.awaitTermination(1, TimeUnit.HOURS);
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
		}
		progress.finish();
		if (failed.get() > 0) {
			System.err.println("Warning: could not load season details for " + failed.get()
					+ " show(s); their episode totals are missing.");
		}
		return counts;
	}
}
