package cc.engeld.traktaverage;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.OptionalDouble;

import cc.engeld.traktaverage.ShowSummary.SeasonSummary;

/** Decides which show ratings on Trakt should be set to the average of all their episode ratings. */
public final class ShowSync {
	private ShowSync() {
	}

	public static class Update {
		public final int showId;
		public final String showTitle;
		public final double average;
		public final int rating;
		public final Integer current; // null if the show isn't rated yet

		Update(int showId, String showTitle, double average, int rating, Integer current) {
			this.showId = showId;
			this.showTitle = showTitle;
			this.average = average;
			this.rating = rating;
			this.current = current;
		}
	}

	/** Only shows where at least the fraction minComplete of the episodes is rated (1.0 = all) and whose Trakt rating differs. */
	public static List<Update> plan(List<ShowSummary> shows, double minComplete) {
		List<Update> updates = new ArrayList<>();
		for (ShowSummary show : shows) {
			if (!Stats.isComplete(show.ratedEpisodes, show.totalEpisodes, minComplete)) {
				continue;
			}
			double mean = show.seasons.stream().flatMap(s -> s.episodes.stream()).mapToInt(e -> e.rating).average()
					.orElse(Double.NaN);
			if (Double.isNaN(mean)) {
				continue;
			}
			int rating = Stats.toTraktRating(mean);
			if (show.traktRating == null || show.traktRating != rating) {
				updates.add(new Update(show.traktId, show.title, Stats.round(OptionalDouble.of(mean)), rating, show.traktRating));
			}
		}
		return updates;
	}

	public static String describe(List<Update> updates) {
		StringBuilder out = new StringBuilder();
		for (Update u : updates) {
			out.append(String.format(Locale.ROOT, "%s - Show: %s -> %d (average %.2f)%n", u.showTitle,
					u.current == null ? "unrated" : String.valueOf(u.current), u.rating, u.average));
		}
		return out.toString();
	}
}
