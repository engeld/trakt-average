package cc.engeld.traktaverage;

import java.util.ArrayList;
import java.util.List;

import cc.engeld.traktaverage.ShowSummary.EpisodeSummary;
import cc.engeld.traktaverage.ShowSummary.SeasonSummary;

/** Decides which season ratings on Trakt should be set to the average of their episode ratings. */
public final class SeasonSync {
	private SeasonSync() {
	}

	public static class Update {
		public final int showId;
		public final String showTitle;
		public final int season;
		public final double average;
		public final int rating;
		public final Integer current; // null if the season isn't rated yet

		Update(int showId, String showTitle, int season, double average, int rating, Integer current) {
			this.showId = showId;
			this.showTitle = showTitle;
			this.season = season;
			this.average = average;
			this.rating = rating;
			this.current = current;
		}
	}

	/**
	 * Only seasons where at least the fraction minComplete of the episodes is rated (the total must
	 * be known; 1.0 = every episode) and whose Trakt rating differs from the rounded average. Specials (season 0) are never touched.
	 */
	public static List<Update> plan(List<ShowSummary> shows, double minComplete) {
		List<Update> updates = new ArrayList<>();
		for (ShowSummary show : shows) {
			for (SeasonSummary season : show.seasons) {
				if (!isComplete(season, minComplete)) {
					continue;
				}
				double mean = season.episodes.stream().mapToInt(e -> e.rating).average().getAsDouble();
				int rating = Stats.toTraktRating(mean);
				if (season.traktRating == null || season.traktRating != rating) {
					updates.add(new Update(show.traktId, show.title, season.number, Stats.round(java.util.OptionalDouble.of(mean)),
							rating, season.traktRating));
				}
			}
		}
		return updates;
	}

	static boolean isComplete(SeasonSummary season, double minComplete) {
		return season.number != 0 && !season.episodes.isEmpty()
				&& Stats.isComplete(season.ratedEpisodes, season.totalEpisodes, minComplete);
	}

	public static String describe(List<Update> updates) {
		StringBuilder out = new StringBuilder();
		for (Update u : updates) {
			out.append(String.format(java.util.Locale.ROOT, "%s - Season %d: %s -> %d (average %.2f)%n", u.showTitle, u.season,
					u.current == null ? "unrated" : String.valueOf(u.current), u.rating, u.average));
		}
		return out.toString();
	}
}
