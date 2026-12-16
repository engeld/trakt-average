package cc.engeld.traktaverage;

import com.uwetrottmann.trakt5.TraktV2;

import okhttp3.OkHttpClient;

/** {@link TraktV2} with automatic 429 retries and support for paged requests. */
public class TraktClient extends TraktV2 {
	public TraktClient(String clientId) {
		super(clientId);
	}

	@Override
	protected void setOkHttpClientDefaults(OkHttpClient.Builder builder) {
		super.setOkHttpClientDefaults(builder);
		builder.addInterceptor(new PageInterceptor());
		builder.addInterceptor(new RetryInterceptor());
	}
}
