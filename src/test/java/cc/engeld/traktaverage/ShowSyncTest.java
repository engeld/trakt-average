package cc.engeld.traktaverage;

import static org.junit.Assert.assertEquals;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import org.junit.Test;

import com.sun.net.httpserver.HttpServer;

import cc.engeld.traktaverage.ShowSummary.EpisodeSummary;
import cc.engeld.traktaverage.ShowSummary.SeasonSummary;

public class ShowSyncTest {
	private static ShowSummary show(int id, Integer total, Integer traktRating, int... ratings) {
		ShowSummary show = new ShowSummary();
		show.traktId = id;
		show.title = "Show " + id;
		show.totalEpisodes = total;
		show.traktRating = traktRating;
		show.ratedEpisodes = ratings.length;
		SeasonSummary season = new SeasonSummary();
		season.number = 1;
		season.episodes = new ArrayList<>();
		for (int r : ratings) {
			EpisodeSummary e = new EpisodeSummary();
			e.rating = r;
			season.episodes.add(e);
		}
		show.seasons = Arrays.asList(season);
		return show;
	}

	@Test
	public void onlyFullyRatedShowsWithADifferentRatingAreUpdated() {
		List<ShowSync.Update> updates = ShowSync.plan(Arrays.asList(
				show(1, 3, null, 7, 8, 8), // 7.67 -> 8
				show(2, 4, null, 10, 10, 10), // incomplete
				show(3, null, null, 10), // total unknown
				show(4, 2, 9, 9, 9)), 1.0); // unchanged
		assertEquals(1, updates.size());
		assertEquals(1, updates.get(0).showId);
		assertEquals(8, updates.get(0).rating);
	}

	@Test
	public void writerPostsShowRatings() throws IOException {
		AtomicReference<String> body = new AtomicReference<>();
		AtomicInteger calls = new AtomicInteger();
		HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
		server.createContext("/sync/ratings", exchange -> {
			body.set(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
			boolean limited = calls.incrementAndGet() == 1; // first attempt is rate limited
			byte[] reply = (limited ? "" : "{\"added\":{\"shows\":1}}").getBytes(StandardCharsets.UTF_8);
			if (limited) {
				exchange.getResponseHeaders().add("Retry-After", "0");
			}
			exchange.sendResponseHeaders(limited ? 429 : 201, reply.length == 0 ? -1 : reply.length);
			if (!limited) {
				exchange.getResponseBody().write(reply);
			}
			exchange.close();
		});
		server.start();
		try {
			List<ShowSync.Update> updates = ShowSync.plan(Arrays.asList(show(42, 2, null, 8, 8)), 1.0);
			int written = new RatingsWriter("http://127.0.0.1:" + server.getAddress().getPort(), "cid", "tok").writeShows(updates);
			assertEquals(1, written);
			assertEquals(2, calls.get());
			assertEquals("{\"shows\":[{\"ids\":{\"trakt\":42},\"rating\":8}]}", body.get());
		} finally {
			server.stop(0);
		}
	}
}
