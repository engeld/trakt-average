package cc.engeld.traktaverage;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class OptionsTest {
	@Test
	public void defaults() {
		Options options = Options.parse(new String[0]);
		assertEquals(Options.Format.TABLE, options.format);
		assertTrue(options.episodes);
		assertFalse(options.help);
	}

	@Test
	public void formatAcceptsBothSyntaxesAndAnyCase() {
		assertEquals(Options.Format.JSON, Options.parse(new String[] { "--format", "json" }).format);
		assertEquals(Options.Format.JSON, Options.parse(new String[] { "--format=JSON" }).format);
		assertTrue(Options.parse(new String[] { "--episodes", "-h" }).episodes);
		assertFalse(Options.parse(new String[] { "--no-episodes" }).episodes);
	}

	@Test(expected = IllegalArgumentException.class)
	public void unknownFormatIsRejected() {
		Options.parse(new String[] { "--format", "xml" });
	}

	@Test(expected = IllegalArgumentException.class)
	public void missingFormatValueIsRejected() {
		Options.parse(new String[] { "--format" });
	}

	@Test(expected = IllegalArgumentException.class)
	public void unknownOptionIsRejected() {
		Options.parse(new String[] { "--nope" });
	}

	@Test
	public void showAcceptsBothSyntaxes() {
		assertEquals("Dark", Options.parse(new String[] { "--show", "Dark" }).show);
		assertEquals("The Wilds", Options.parse(new String[] { "--show=The Wilds" }).show);
	}

	@Test(expected = IllegalArgumentException.class)
	public void showNeedsATitle() {
		Options.parse(new String[] { "--show" });
	}

	@Test
	public void minCompleteAcceptsFractionsAndPercentages() {
		assertEquals(1.0, Options.parse(new String[0]).minComplete, 0);
		assertEquals(0.8, Options.parse(new String[] { "--min-complete", "0.8" }).minComplete, 1e-9);
		assertEquals(0.8, Options.parse(new String[] { "--min-complete=80%" }).minComplete, 1e-9);
	}

	@Test(expected = IllegalArgumentException.class)
	public void minCompleteMustBeInRange() {
		Options.parse(new String[] { "--min-complete", "1.5" });
	}
}
