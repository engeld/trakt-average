package cc.engeld.traktaverage;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.Test;

public class StatsTest {
	@Test
	public void averageIsNotTruncated() {
		assertEquals(8.5, Stats.average(Arrays.asList(8, 9)).getAsDouble(), 0.0001);
	}

	@Test
	public void averageOfNothingIsEmpty() {
		assertFalse(Stats.average(Collections.<Integer>emptyList()).isPresent());
		assertFalse(Stats.average(null).isPresent());
	}

	@Test
	public void averageOverAllEpisodesWeighsLongSeasonsMore() {
		// season 1: 10 episodes rated 6, season 2: 2 episodes rated 10
		List<Integer> all = new ArrayList<>(Collections.nCopies(10, 6));
		all.addAll(Arrays.asList(10, 10));
		assertEquals(6.6667, Stats.average(all).getAsDouble(), 0.0001); // mean of season means would be 8.0
	}

	@Test
	public void formatUsesTwoDecimals() {
		assertEquals("8.50", Stats.format(Stats.round(Stats.average(Arrays.asList(8, 9)))));
		assertEquals("6.67", Stats.format(Stats.round(Stats.average(Arrays.asList(6, 7, 7)))));
		assertEquals("n/a", Stats.format(Stats.round(Stats.average(null))));
	}

	@Test
	public void episodeCodeIsZeroPaddedWithoutExtraZeros() {
		assertEquals("S01E05", Stats.episodeCode(1, 5));
		assertEquals("S10E12", Stats.episodeCode(10, 12));
		assertEquals("S12E103", Stats.episodeCode(12, 103));
	}
}
