package cc.engeld.traktaverage;

import java.io.PrintStream;

/**
 * Progress line on stderr. On a terminal it is updated in place; otherwise (logs, CI, redirected
 * output) only a start and an end line are printed instead of hundreds of carriage returns.
 */
public class Progress {
	private final PrintStream out;
	private final boolean live;
	private final String label;
	private final int total;
	private int done;

	public Progress(PrintStream out, boolean live, String label, int total) {
		this.out = out;
		this.live = live;
		this.label = label;
		this.total = total;
		if (!live) {
			out.println(label + " (" + total + ")...");
		}
	}

	/** Live updates need a terminal; System.console() is null when stdin or stdout is redirected. */
	public static boolean isInteractive() {
		return System.console() != null;
	}

	public synchronized void tick() {
		done++;
		if (live) {
			out.print("\r" + label + ": " + done + "/" + total);
		}
	}

	public synchronized void finish() {
		out.println(live ? "" : label + ": done");
	}
}
