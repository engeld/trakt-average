package cc.engeld.traktaverage;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.Test;

import com.sun.net.httpserver.HttpServer;

import cc.engeld.traktaverage.ShowSummary.EpisodeSummary;
import cc.engeld.traktaverage.ShowSummary.SeasonSummary;

public class SeasonSyncTest {
	private static SeasonSummary season(int number, Integer total, Integer traktRating, int... ratings) {
		SeasonSummary s = new SeasonSummary();
		s.number = number;
		s.totalEpisodes = total;
		s.traktRating = traktRating;
		s.ratedEpisodes = ratings.length;
		s.episodes = new ArrayList<>();
		for (int r : ratings) {
			EpisodeSummary e = new EpisodeSummary();
			e.rating = r;
			s.episodes.add(e);
		}
		return s;
	}

	private static ShowSummary show(SeasonSummary... seasons) {
		ShowSummary show = new ShowSummary();
		show.traktId = 42;
		show.title = "Show";
		show.seasons = Arrays.asList(seasons);
		return show;
	}

	@Test
	public void onlyCompleteSeasonsAreUpdated() {
		List<SeasonSync.Update> updates = SeasonSync.plan(Arrays.asList(show(
				season(1, 3, null, 8, 8, 9), // complete -> 8.33 -> 8
				season(2, 4, null, 10, 10, 10), // incomplete
				season(3, null, null, 10), // total unknown
				season(0, 1, null, 10))), 1.0); // specials
		assertEquals(1, updates.size());
		assertEquals(1, updates.get(0).season);
		assertEquals(8, updates.get(0).rating);
	}

	@Test
	public void roundsHalfUpAndSkipsUnchangedSeasons() {
		List<SeasonSync.Update> updates = SeasonSync.plan(Arrays.asList(show(
				season(1, 2, 7, 7, 8), // 7.5 -> 8, was 7
				season(2, 2, 9, 9, 9))), 1.0); // already 9
		assertEquals(1, updates.size());
		assertEquals(8, updates.get(0).rating);
		assertEquals(Integer.valueOf(7), updates.get(0).current);
	}

	@Test
	public void writerPostsSeasonsGroupedByShow() throws IOException {
		AtomicReference<String> body = new AtomicReference<>();
		AtomicReference<String> auth = new AtomicReference<>();
		HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
		server.createContext("/sync/ratings", exchange -> {
			body.set(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
			auth.set(exchange.getRequestHeaders().getFirst("Authorization"));
			byte[] reply = "{\"added\":{\"seasons\":2}}".getBytes(StandardCharsets.UTF_8);
			exchange.sendResponseHeaders(201, reply.length);
			exchange.getResponseBody().write(reply);
			exchange.close();
		});
		server.start();
		try {
			List<SeasonSync.Update> updates = SeasonSync.plan(Arrays.asList(show(season(1, 1, null, 8), season(2, 1, null, 6))), 1.0);
			int written = new RatingsWriter("http://127.0.0.1:" + server.getAddress().getPort(), "cid", "tok").writeSeasons(updates);
			assertEquals(2, written);
			assertEquals("Bearer tok", auth.get());
			assertEquals("{\"shows\":[{\"ids\":{\"trakt\":42},\"seasons\":[{\"number\":1,\"rating\":8},{\"number\":2,\"rating\":6}]}]}",
					body.get());
		} finally {
			server.stop(0);
		}
	}

	@Test
	public void applyNeedsSync() {
		try {
			Options.parse(new String[] { "--apply" });
		} catch (IllegalArgumentException e) {
			assertTrue(e.getMessage().contains("--sync-seasons"));
			return;
		}
		throw new AssertionError("expected IllegalArgumentException");
	}

	@Test
	public void minCompleteLetsMostlyRatedSeasonsThrough() {
		List<ShowSummary> shows = Arrays.asList(show(season(1, 10, null, 8, 8, 8, 8, 8, 8, 8, 8, 8), season(2, 10, null, 8)));
		assertEquals(0, SeasonSync.plan(shows, 1.0).size());
		List<SeasonSync.Update> updates = SeasonSync.plan(shows, 0.9);
		assertEquals(1, updates.size());
		assertEquals(1, updates.get(0).season);
	}
}
