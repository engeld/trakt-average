package cc.engeld.traktaverage;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.junit.Test;

import com.uwetrottmann.trakt5.entities.Episode;
import com.uwetrottmann.trakt5.entities.RatedEpisode;
import com.uwetrottmann.trakt5.entities.RatedSeason;
import com.uwetrottmann.trakt5.entities.RatedShow;
import com.uwetrottmann.trakt5.entities.Season;
import com.uwetrottmann.trakt5.entities.Show;
import com.uwetrottmann.trakt5.entities.ShowIds;
import com.uwetrottmann.trakt5.enums.Rating;

public class GroupingTest {
	private static Show show(int traktId, String title) {
		Show show = new Show();
		show.title = title;
		show.ids = new ShowIds();
		show.ids.trakt = traktId;
		return show;
	}

	private static RatedEpisode episode(Show show, int season, int number, Rating rating) {
		RatedEpisode rated = new RatedEpisode();
		rated.show = show;
		rated.episode = new Episode();
		rated.episode.season = season;
		rated.episode.number = number;
		rated.rating = rating;
		return rated;
	}

	private static RatedSeason season(Show show, int number, Rating rating) {
		RatedSeason rated = new RatedSeason();
		rated.show = show;
		rated.season = new Season();
		rated.season.number = number;
		rated.rating = rating;
		return rated;
	}

	@Test
	public void showsWithTheSameTitleStaySeparate() {
		Show original = show(1, "Battlestar Galactica");
		Show reboot = show(2, "Battlestar Galactica");

		Map<Integer, Map<Integer, List<RatedEpisode>>> grouped = Grouping.episodesByShowAndSeason(Arrays.asList(
				episode(original, 1, 1, Rating.WEAKSAUCE), episode(reboot, 1, 1, Rating.SUPERB),
				episode(reboot, 1, 2, Rating.GREAT)));

		assertEquals(2, grouped.size());
		assertEquals(1, grouped.get(1).get(1).size());
		assertEquals(2, grouped.get(2).get(1).size());
	}

	@Test
	public void episodesAreGroupedBySeasonInOrder() {
		Show show = show(1, "Show");
		Map<Integer, List<RatedEpisode>> seasons = Grouping.episodesByShowAndSeason(Arrays.asList(
				episode(show, 10, 1, Rating.GOOD), episode(show, 2, 1, Rating.GOOD), episode(show, 2, 2, Rating.GOOD)))
				.get(1);

		assertEquals(Arrays.asList(2, 10), Arrays.asList(seasons.keySet().toArray()));
		assertEquals(2, seasons.get(2).size());
	}

	@Test
	public void everyRatedSeasonOfAShowIsKept() {
		Show show = show(1, "Show");
		Map<Integer, Map<Integer, RatedSeason>> seasons = Grouping.seasonsByShowAndNumber(
				Arrays.asList(season(show, 1, Rating.GOOD), season(show, 2, Rating.SUPERB), season(show, 3, Rating.FAIR)));

		assertEquals(3, seasons.get(1).size());
		assertEquals(Rating.SUPERB, seasons.get(1).get(2).rating);
		assertNull(seasons.get(1).get(4));
	}

	@Test
	public void ratedShowsAreIndexedById() {
		RatedShow a = new RatedShow();
		a.show = show(1, "Same Title");
		RatedShow b = new RatedShow();
		b.show = show(2, "Same Title");

		Map<Integer, RatedShow> shows = Grouping.showsById(Arrays.asList(a, b));
		assertEquals(2, shows.size());
		assertEquals(b, shows.get(2));
	}

	@Test
	public void filterByTitleMatchesSubstringsIgnoringCase() {
		List<RatedEpisode> episodes = Arrays.asList(episode(show(1, "Dark"), 1, 1, Rating.GOOD),
				episode(show(2, "Dark Matter"), 1, 1, Rating.GOOD), episode(show(3, "Glee"), 1, 1, Rating.GOOD));
		Map<Integer, Map<Integer, List<RatedEpisode>>> grouped = Grouping.episodesByShowAndSeason(episodes);
		assertEquals(2, Grouping.filterByTitle(grouped, "dARK").size());
		assertEquals(1, Grouping.filterByTitle(grouped, "glee").size());
		assertEquals(0, Grouping.filterByTitle(grouped, "nothing").size());
		assertEquals(3, Grouping.filterByTitle(grouped, null).size());
	}
}
