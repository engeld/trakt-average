package cc.engeld.traktaverage;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.List;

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

		return Summaries.build(Grouping.episodesByShowAndSeason(episodes),
				withTraktRatings ? Grouping.seasonsByShowAndNumber(Arrays.asList(traktSeason)) : null,
				withTraktRatings ? Grouping.showsById(Arrays.asList(traktShow)) : null);
	}

	@Test
	public void summaryAveragesAllEpisodesAndJoinsTraktRatings() {
		ShowSummary show = summaries(true).get(0);

		assertEquals(5, show.ratedEpisodes);
		assertEquals(6.8, show.average, 0.0001);
		assertEquals(Integer.valueOf(7), show.traktRating);
		assertEquals(6.0, show.seasons.get(0).average, 0.0001);
		assertEquals(Integer.valueOf(6), show.seasons.get(0).traktRating);
		assertNull(show.seasons.get(1).traktRating);
	}

	@Test
	public void missingTraktRatingsAreTolerated() {
		ShowSummary show = summaries(false).get(0);
		assertNull(show.traktRating);
		assertNull(show.seasons.get(0).traktRating);
	}

	@Test
	public void tableShowsSeasonsAndShowRow() {
		String table = new TableFormatter(false).format(summaries(true));
		String[] lines = table.split("\n");

		assertEquals("Some Show", lines[0]);
		assertTrue(lines[1].matches("  +Rated eps  Average  Trakt"));
		assertTrue(lines[3].matches("  Season 1 +4  +6\\.00  +6"));
		assertTrue(lines[4].matches("  Season 2 +1  +10\\.00  +-"));
		assertTrue(lines[6].matches("  Show +5  +6\\.80  +7"));
	}

	@Test
	public void tableListsEpisodesOnRequest() {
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
