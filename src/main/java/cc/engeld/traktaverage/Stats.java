package cc.engeld.traktaverage;

import java.util.List;
import java.util.OptionalDouble;

public final class Stats {
	private Stats() {
	}

	public static OptionalDouble average(List<Integer> values) {
		if (values == null || values.isEmpty()) {
			return OptionalDouble.empty();
		}
		long sum = 0;
		for (Integer value : values) {
			sum += value;
		}
		return OptionalDouble.of((double) sum / values.size());
	}

	/** Rounds to two decimals; null if there is nothing to average. */
	public static Double round(OptionalDouble average) {
		return average.isPresent() ? Math.round(average.getAsDouble() * 100) / 100.0 : null;
	}

	/** Two decimals, e.g. 8.50, or "n/a" if there is nothing to show. */
	public static String format(Double average) {
		return average == null ? "n/a" : String.format(java.util.Locale.ROOT, "%.2f", average);
	}

	/** e.g. S01E05, S10E12 */
	public static String episodeCode(int season, int number) {
		return String.format("S%02dE%02d", season, number);
	}

	/** Rounds half up to Trakt's 1-10 scale. */
	public static int toTraktRating(double mean) {
		return (int) Math.max(1, Math.min(10, Math.round(mean)));
	}

	/** True if rated/total reaches the fraction (1.0 = all episodes rated); an unknown or empty total never does. */
	public static boolean isComplete(int rated, Integer total, double minComplete) {
		return total != null && total > 0 && rated > 0 && rated >= Math.ceil(total * minComplete - 1e-9);
	}
}
