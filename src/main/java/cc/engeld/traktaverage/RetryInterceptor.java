package cc.engeld.traktaverage;

import java.io.IOException;

import okhttp3.Interceptor;
import okhttp3.Response;

/** Waits and retries requests that Trakt rejected with HTTP 429, as told by Retry-After. */
public class RetryInterceptor implements Interceptor {
	@Override
	public Response intercept(Chain chain) throws IOException {
		Response response = chain.proceed(chain.request());
		for (int attempt = 0; response.code() == 429 && attempt < Retry.MAX_RETRIES; attempt++) {
			int seconds = Retry.waitSeconds(response.header("Retry-After"));
			response.close();
			try {
				Thread.sleep(seconds * 1000L);
			} catch (InterruptedException e) {
				Thread.currentThread().interrupt();
				throw new IOException("Interrupted", e);
			}
			response = chain.proceed(chain.request());
		}
		return response;
	}
}
