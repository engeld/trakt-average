package cc.engeld.traktaverage;

import java.util.List;

/** Calculated averages for one show, next to the ratings already on Trakt. Serialized as-is for JSON output. */
public class ShowSummary {
	public int traktId;
	public String title;
	public int ratedEpisodes;
	public Integer totalEpisodes; // null if unknown
	public Double average; // null if nothing to average
	public Integer traktRating; // null if the show isn't rated on Trakt
	public List<SeasonSummary> seasons;

	public static class SeasonSummary {
		public int number;
		public int ratedEpisodes;
		public Integer totalEpisodes;
		public Double average;
		public Integer traktRating;
		public List<EpisodeSummary> episodes;
	}

	public static class EpisodeSummary {
		public String code;
		public String title;
		public int rating;
	}
}
