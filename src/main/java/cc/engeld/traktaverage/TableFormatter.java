package cc.engeld.traktaverage;

import java.util.ArrayList;
import java.util.List;

import cc.engeld.traktaverage.ShowSummary.EpisodeSummary;
import cc.engeld.traktaverage.ShowSummary.SeasonSummary;

/** Plain-text report: one small table per show. */
public class TableFormatter implements ReportFormatter {
	private final boolean withEpisodes;

	public TableFormatter(boolean withEpisodes) {
		this.withEpisodes = withEpisodes;
	}

	@Override
	public String format(List<ShowSummary> shows) {
		StringBuilder out = new StringBuilder();
		for (ShowSummary show : shows) {
			out.append(show.title).append('\n');

			List<String[]> rows = new ArrayList<>();
			rows.add(new String[] { "", "Rated eps", "Average", "Trakt" });
			for (SeasonSummary season : show.seasons) {
				rows.add(new String[] { "Season " + season.number, rated(season.ratedEpisodes, season.totalEpisodes),
						Stats.format(season.average), rating(season.traktRating) });
				if (withEpisodes) {
					for (EpisodeSummary episode : season.episodes) {
						rows.add(new String[] { "  " + episode.code + " " + episode.title, "",
								String.valueOf(episode.rating), "" });
					}
				}
			}
			rows.add(new String[] { "Show", rated(show.ratedEpisodes, show.totalEpisodes), Stats.format(show.average),
					rating(show.traktRating) });

			appendTable(out, rows);
			out.append('\n');
		}
		return out.toString();
	}

	private static String rated(int rated, Integer total) {
		return total == null ? String.valueOf(rated) : rated + "/" + total;
	}

	private static String rating(Integer rating) {
		return rating == null ? "-" : rating.toString();
	}

	private static void appendTable(StringBuilder out, List<String[]> rows) {
		int[] widths = new int[rows.get(0).length];
		for (String[] row : rows) {
			for (int i = 0; i < row.length; i++) {
				widths[i] = Math.max(widths[i], row[i].length());
			}
		}
		for (int r = 0; r < rows.size(); r++) {
			String[] row = rows.get(r);
			StringBuilder line = new StringBuilder("  ");
			for (int i = 0; i < row.length; i++) {
				// first column left-aligned, numbers right-aligned
				line.append(i == 0 ? pad(row[i], widths[i], false) : pad(row[i], widths[i], true));
				line.append(i < row.length - 1 ? "  " : "");
			}
			out.append(line.toString().replaceAll("\\s+$", "")).append('\n');
			if (r == 0 || r == rows.size() - 2) {
				out.append("  ").append("-".repeat(line.length() - 2)).append('\n');
			}
		}
	}

	private static String pad(String value, int width, boolean right) {
		String padding = " ".repeat(width - value.length());
		return right ? padding + value : value + padding;
	}
}
