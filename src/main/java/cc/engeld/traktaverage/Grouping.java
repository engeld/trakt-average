package cc.engeld.traktaverage;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import com.uwetrottmann.trakt5.entities.RatedEpisode;
import com.uwetrottmann.trakt5.entities.RatedSeason;
import com.uwetrottmann.trakt5.entities.RatedShow;

/** Indexes Trakt ratings by the unique Trakt show id (titles are not unique). */
public final class Grouping {
	private Grouping() {
	}

	/** show id -> season number -> rated episodes; sorted by id/season for stable output. */
	public static Map<Integer, Map<Integer, List<RatedEpisode>>> episodesByShowAndSeason(List<RatedEpisode> episodes) {
		Map<Integer, Map<Integer, List<RatedEpisode>>> grouped = new TreeMap<>();
		for (RatedEpisode episode : episodes) {
			grouped.computeIfAbsent(episode.show.ids.trakt, id -> new TreeMap<>())
					.computeIfAbsent(episode.episode.season, season -> new ArrayList<>()).add(episode);
		}
		return grouped;
	}

	/** show id -> season number -> the user's rating for that season. */
	public static Map<Integer, Map<Integer, RatedSeason>> seasonsByShowAndNumber(List<RatedSeason> seasons) {
		Map<Integer, Map<Integer, RatedSeason>> indexed = new HashMap<>();
		for (RatedSeason season : seasons) {
			indexed.computeIfAbsent(season.show.ids.trakt, id -> new HashMap<>()).put(season.season.number, season);
		}
		return indexed;
	}

	public static Map<Integer, RatedShow> showsById(List<RatedShow> shows) {
		Map<Integer, RatedShow> indexed = new HashMap<>();
		for (RatedShow show : shows) {
			indexed.put(show.show.ids.trakt, show);
		}
		return indexed;
	}
}
