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

	/** Season and show maps may be null if they could not be loaded. Shows are sorted by title. */
	public static List<ShowSummary> build(Map<Integer, Map<Integer, List<RatedEpisode>>> episodes,
			Map<Integer, Map<Integer, RatedSeason>> traktSeasons, Map<Integer, RatedShow> traktShows) {
		List<ShowSummary> result = new ArrayList<>();

		for (Entry<Integer, Map<Integer, List<RatedEpisode>>> showEntry : episodes.entrySet()) {
			Integer showId = showEntry.getKey();
			ShowSummary show = new ShowSummary();
			show.traktId = showId;
			show.title = showEntry.getValue().values().iterator().next().get(0).show.title;
			show.seasons = new ArrayList<>();

			List<Integer> showRatings = new ArrayList<>(); // every rated episode, not the mean of season means
			for (Entry<Integer, List<RatedEpisode>> seasonEntry : showEntry.getValue().entrySet()) {
				SeasonSummary season = new SeasonSummary();
				season.number = seasonEntry.getKey();
				season.episodes = new ArrayList<>();

				List<Integer> seasonRatings = new ArrayList<>();
				for (RatedEpisode rated : seasonEntry.getValue()) {
					EpisodeSummary episode = new EpisodeSummary();
					episode.code = Stats.episodeCode(rated.episode.season, rated.episode.number);
					episode.title = rated.episode.title;
					episode.rating = rated.rating.value;
					season.episodes.add(episode);
					seasonRatings.add(episode.rating);
				}
				season.ratedEpisodes = seasonRatings.size();
				season.average = Stats.round(Stats.average(seasonRatings));

				RatedSeason traktSeason = traktSeasons == null || !traktSeasons.containsKey(showId) ? null
						: traktSeasons.get(showId).get(season.number);
				season.traktRating = traktSeason == null ? null : traktSeason.rating.value;

				show.seasons.add(season);
				showRatings.addAll(seasonRatings);
			}

			show.ratedEpisodes = showRatings.size();
			show.average = Stats.round(Stats.average(showRatings));
			RatedShow traktShow = traktShows == null ? null : traktShows.get(showId);
			show.traktRating = traktShow == null ? null : traktShow.rating.value;
			result.add(show);
		}

		result.sort(Comparator.comparing((ShowSummary s) -> s.title.toLowerCase()).thenComparingInt(s -> s.traktId));
		return result;
	}
}
