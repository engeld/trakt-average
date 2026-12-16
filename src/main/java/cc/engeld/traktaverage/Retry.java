package cc.engeld.traktaverage;

/** Shared handling of Trakt's HTTP 429 (rate limited) responses. */
public final class Retry {
	public static final int MAX_RETRIES = 3;
	private static final int MAX_WAIT_SECONDS = 60;
	private static final int DEFAULT_WAIT_SECONDS = 5;

	private Retry() {
	}

	/** Seconds to wait according to the Retry-After header; a default if it is missing or unusable. */
	public static int waitSeconds(String retryAfter) {
		try {
			return Math.min(MAX_WAIT_SECONDS, Math.max(0, Integer.parseInt(retryAfter.trim())));
		} catch (NumberFormatException | NullPointerException e) {
			return DEFAULT_WAIT_SECONDS;
		}
	}
}
