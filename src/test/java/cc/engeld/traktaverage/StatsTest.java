package cc.engeld.traktaverage;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

import java.util.Arrays;
import java.util.Collections;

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
	public void episodeCodeIsZeroPaddedWithoutExtraZeros() {
		assertEquals("S01E05", Stats.episodeCode(1, 5));
		assertEquals("S10E12", Stats.episodeCode(10, 12));
		assertEquals("S12E103", Stats.episodeCode(12, 103));
	}
}
