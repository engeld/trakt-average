package cc.engeld.traktaverage;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.Test;

import com.google.gson.JsonArray;
import com.google.gson.JsonParser;
import com.uwetrottmann.trakt5.entities.Episode;
import com.uwetrottmann.trakt5.entities.RatedEpisode;
import com.uwetrottmann.trakt5.entities.RatedSeason;
import com.uwetrottmann.trakt5.entities.RatedShow;
import com.uwetrottmann.trakt5.entities.Season;
import com.uwetrottmann.trakt5.entities.Show;
import com.uwetrottmann.trakt5.entities.ShowIds;
import com.uwetrottmann.trakt5.enums.Rating;

public class ReportTest {
	private static Show show(int id, String title) {
		Show show = new Show();
		show.title = title;
		show.ids = new ShowIds();
		show.ids.trakt = id;
		return show;
	}

	private static RatedEpisode episode(Show show, int season, int number, int rating) {
		RatedEpisode rated = new RatedEpisode();
		rated.show = show;
		rated.episode = new Episode();
		rated.episode.season = season;
		rated.episode.number = number;
		rated.episode.title = "Ep " + number;
		rated.rating = Rating.fromValue(rating);
		return rated;
	}

	/** Season 1: 6, 6, 6, 6 / season 2: 10 -> season means 6 and 10, episode mean 6.8. Season 1 is rated 7 on Trakt. */
	private List<ShowSummary> summaries(boolean withTraktRatings) {
		Show show = show(1, "Some Show");
		List<RatedEpisode> episodes = Arrays.asList(episode(show, 1, 1, 6), episode(show, 1, 2, 6),
				episode(show, 1, 3, 6), episode(show, 1, 4, 6), episode(show, 2, 1, 10));

		RatedSeason traktSeason = new RatedSeason();
		traktSeason.show = show;
		traktSeason.season = new Season();
		traktSeason.season.number = 1;
		traktSeason.rating = Rating.FAIR;
		RatedShow traktShow = new RatedShow();
		traktShow.show = show;
		traktShow.rating = Rating.GOOD;

		Map<Integer, Integer> counts = new HashMap<>();
		counts.put(0, 3); // specials: not counted unless rated
		counts.put(1, 10);
		counts.put(2, 8);
		counts.put(3, 12); // not rated at all

		return Summaries.build(Grouping.episodesByShowAndSeason(episodes),
				withTraktRatings ? Grouping.seasonsByShowAndNumber(Arrays.asList(traktSeason)) : null,
				withTraktRatings ? Grouping.showsById(Arrays.asList(traktShow)) : null,
				withTraktRatings ? Collections.singletonMap(1, counts) : null);
	}

	@Test
	public void summaryAveragesAllEpisodesAndJoinsTraktRatings() {
		ShowSummary show = summaries(true).get(0);

		assertEquals(5, show.ratedEpisodes);
		assertEquals(Integer.valueOf(30), show.totalEpisodes); // 10 + 8 + 12, without specials
		assertEquals(Integer.valueOf(10), show.seasons.get(0).totalEpisodes);
		assertEquals(6.8, show.average, 0.0001);
		assertEquals(Integer.valueOf(7), show.traktRating);
		assertEquals(6.0, show.seasons.get(0).average, 0.0001);
		assertEquals(Integer.valueOf(6), show.seasons.get(0).traktRating);
		assertNull(show.seasons.get(1).traktRating);
	}

	@Test
	public void episodesAreListedInEpisodeOrder() {
		Show show = show(1, "Show");
		List<ShowSummary> summaries = Summaries.build(Grouping.episodesByShowAndSeason(
				Arrays.asList(episode(show, 1, 9, 7), episode(show, 1, 2, 7), episode(show, 1, 5, 7))), null, null, null);

		assertEquals("S01E02", summaries.get(0).seasons.get(0).episodes.get(0).code);
		assertEquals("S01E09", summaries.get(0).seasons.get(0).episodes.get(2).code);
	}

	@Test
	public void missingTraktRatingsAreTolerated() {
		ShowSummary show = summaries(false).get(0);
		assertNull(show.traktRating);
		assertNull(show.seasons.get(0).traktRating);
		assertNull(show.totalEpisodes);
		assertNull(show.seasons.get(0).totalEpisodes);
	}

	@Test
	public void tableShowsSeasonsAndShowRow() {
		String table = new TableFormatter(false).format(summaries(true));
		String[] lines = table.split("\n");

		assertEquals("Some Show", lines[0]);
		assertTrue(lines[1].matches("  +Rated eps  Average  Trakt"));
		assertTrue(lines[3].matches("  Season 1 +4/10  +6\\.00  +6"));
		assertTrue(lines[4].matches("  Season 2 +1/8  +10\\.00  +-"));
		assertTrue(lines[6].matches("  Show +5/30  +6\\.80  +7"));
	}

	@Test
	public void tableListsEpisodesUnlessDisabled() {
		String table = new TableFormatter(true).format(summaries(true));
		assertTrue(table.contains("S01E02 Ep 2"));
		assertTrue(table.contains("S02E01 Ep 1"));
		assertTrue(!new TableFormatter(false).format(summaries(true)).contains("S01E02"));
	}

	@Test
	public void jsonIsParseableAndKeepsNulls() {
		JsonArray json = JsonParser.parseString(new JsonFormatter().format(summaries(true))).getAsJsonArray();

		assertEquals(1, json.size());
		assertEquals("Some Show", json.get(0).getAsJsonObject().get("title").getAsString());
		assertEquals(6.8, json.get(0).getAsJsonObject().get("average").getAsDouble(), 0.0001);
		assertTrue(json.get(0).getAsJsonObject().getAsJsonArray("seasons").get(1).getAsJsonObject().get("traktRating")
				.isJsonNull());
	}
}
