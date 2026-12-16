package cc.engeld.traktaverage;

import static org.junit.Assert.assertEquals;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.Test;

import com.sun.net.httpserver.HttpServer;

import okhttp3.OkHttpClient;
import retrofit2.Call;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.http.GET;

public class PagingTest {
	interface Api {
		@GET("items")
		Call<List<String>> items();
	}

	@Test
	public void collectsAllPagesAndRetriesRateLimitedRequests() throws IOException {
		AtomicInteger limited = new AtomicInteger();
		HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
		server.createContext("/items", exchange -> {
			String query = exchange.getRequestURI().getQuery();
			boolean page2 = query.contains("page=2");
			if (page2 && limited.getAndIncrement() == 0) { // page 2 is rate limited once
				exchange.getResponseHeaders().add("Retry-After", "0");
				exchange.sendResponseHeaders(429, -1);
				exchange.close();
				return;
			}
			byte[] reply = (page2 ? "[\"c\"]" : "[\"a\",\"b\"]").getBytes(StandardCharsets.UTF_8);
			exchange.getResponseHeaders().add("X-Pagination-Page-Count", "2");
			exchange.sendResponseHeaders(200, reply.length);
			exchange.getResponseBody().write(reply);
			exchange.close();
		});
		server.start();
		try {
			OkHttpClient client = new OkHttpClient.Builder().addInterceptor(new PageInterceptor())
					.addInterceptor(new RetryInterceptor()).build();
			Api api = new Retrofit.Builder().baseUrl("http://127.0.0.1:" + server.getAddress().getPort() + "/")
					.client(client).addConverterFactory(GsonConverterFactory.create()).build().create(Api.class);
			assertEquals(Arrays.asList("a", "b", "c"), RatingsClient.allPages("items", api::items));
			assertEquals(2, limited.get());
		} finally {
			server.stop(0);
		}
	}

	@Test
	public void waitSecondsIsBoundedWithADefault() {
		assertEquals(0, Retry.waitSeconds("0"));
		assertEquals(60, Retry.waitSeconds("600"));
		assertEquals(5, Retry.waitSeconds(null));
		assertEquals(5, Retry.waitSeconds("soon"));
	}
}
