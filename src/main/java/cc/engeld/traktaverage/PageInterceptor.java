package cc.engeld.traktaverage;

import java.io.IOException;

import okhttp3.HttpUrl;
import okhttp3.Interceptor;
import okhttp3.Response;

/**
 * Adds page/limit query parameters to requests made while {@link #request(int, int)} is active on
 * the current thread. trakt-java's rating calls have no paging parameters of their own.
 */
public class PageInterceptor implements Interceptor {
	private static final ThreadLocal<int[]> CURRENT = new ThreadLocal<>();

	/** Subsequent requests on this thread ask for the given page; pass page 0 to stop. */
	public static void request(int page, int limit) {
		if (page <= 0) {
			CURRENT.remove();
		} else {
			CURRENT.set(new int[] { page, limit });
		}
	}

	@Override
	public Response intercept(Chain chain) throws IOException {
		int[] paging = CURRENT.get();
		if (paging == null) {
			return chain.proceed(chain.request());
		}
		HttpUrl url = chain.request().url().newBuilder().setQueryParameter("page", String.valueOf(paging[0]))
				.setQueryParameter("limit", String.valueOf(paging[1])).build();
		return chain.proceed(chain.request().newBuilder().url(url).build());
	}
}
