package cc.engeld.traktaverage;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.uwetrottmann.trakt5.entities.RatedEpisode;
import com.uwetrottmann.trakt5.entities.RatedSeason;
import com.uwetrottmann.trakt5.entities.RatedShow;

import cc.engeld.traktaverage.ShowSummary.EpisodeSummary;
import cc.engeld.traktaverage.ShowSummary.SeasonSummary;

/** Calculates the averages; no I/O, no formatting. */
public final class Summaries {
	private Summaries() {
	}

	/**
	 * Trakt season/show ratings and episode counts (show id -> season -> total episodes) may be
	 * null, or lack a show, if they could not be loaded. Shows are sorted by title.
	 */
	public static List<ShowSummary> build(Map<Integer, Map<Integer, List<RatedEpisode>>> episodes,
			Map<Integer, Map<Integer, RatedSeason>> traktSeasons, Map<Integer, RatedShow> traktShows,
			Map<Integer, Map<Integer, Integer>> episodeCounts) {
		List<ShowSummary> result = new ArrayList<>();

		for (Entry<Integer, Map<Integer, List<RatedEpisode>>> showEntry : episodes.entrySet()) {
			Integer showId = showEntry.getKey();
			ShowSummary show = new ShowSummary();
			show.traktId = showId;
			show.title = showEntry.getValue().values().iterator().next().get(0).show.title;
			show.seasons = new ArrayList<>();
			Map<Integer, Integer> counts = episodeCounts == null ? null : episodeCounts.get(showId);

			List<Integer> showRatings = new ArrayList<>(); // every rated episode, not the mean of season means
			for (Entry<Integer, List<RatedEpisode>> seasonEntry : showEntry.getValue().entrySet()) {
				SeasonSummary season = new SeasonSummary();
				season.number = seasonEntry.getKey();
				season.episodes = new ArrayList<>();

				List<Integer> seasonRatings = new ArrayList<>();
				List<RatedEpisode> ordered = new ArrayList<>(seasonEntry.getValue());
				ordered.sort(Comparator.comparingInt((RatedEpisode e) -> e.episode.number));
				for (RatedEpisode rated : ordered) {
					EpisodeSummary episode = new EpisodeSummary();
					episode.code = Stats.episodeCode(rated.episode.season, rated.episode.number);
					episode.title = rated.episode.title;
					episode.rating = rated.rating.value;
					season.episodes.add(episode);
					seasonRatings.add(episode.rating);
				}
				season.ratedEpisodes = seasonRatings.size();
				season.totalEpisodes = counts == null ? null : counts.get(season.number);
				season.average = Stats.round(Stats.average(seasonRatings));

				RatedSeason traktSeason = traktSeasons == null || !traktSeasons.containsKey(showId) ? null
						: traktSeasons.get(showId).get(season.number);
				season.traktRating = traktSeason == null ? null : traktSeason.rating.value;

				show.seasons.add(season);
				showRatings.addAll(seasonRatings);
			}

			show.ratedEpisodes = showRatings.size();
			show.totalEpisodes = totalEpisodes(counts, showEntry.getValue().containsKey(0));
			show.average = Stats.round(Stats.average(showRatings));
			RatedShow traktShow = traktShows == null ? null : traktShows.get(showId);
			show.traktRating = traktShow == null ? null : traktShow.rating.value;
			result.add(show);
		}

		result.sort(Comparator.comparing((ShowSummary s) -> s.title.toLowerCase()).thenComparingInt(s -> s.traktId));
		return result;
	}

	/** Sum over all seasons; specials (season 0) only count if the user rated one. */
	private static Integer totalEpisodes(Map<Integer, Integer> counts, boolean specialsRated) {
		if (counts == null) {
			return null;
		}
		int total = 0;
		for (Entry<Integer, Integer> season : counts.entrySet()) {
			if (season.getKey() != 0 || specialsRated) {
				total += season.getValue();
			}
		}
		return total;
	}
}
