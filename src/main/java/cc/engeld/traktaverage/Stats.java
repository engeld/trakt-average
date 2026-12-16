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

	/** e.g. S01E05, S10E12 */
	public static String episodeCode(int season, int number) {
		return String.format("S%02dE%02d", season, number);
	}
}
