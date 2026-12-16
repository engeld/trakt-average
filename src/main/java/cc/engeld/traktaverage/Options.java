package cc.engeld.traktaverage;

import java.util.Locale;

/** Command line options. */
public class Options {
	public enum Format {
		TABLE, JSON
	}

	public static final String USAGE = "Usage: traktaverage [--format table|json] [--show TITLE] [--no-episodes] [--sync-seasons] [--sync-shows] [--min-complete FRACTION] [--apply] [--check] [--help]\n"
			+ "  --format   output format (default: table)\n"
			+ "  --show     only shows whose title contains TITLE (case-insensitive)\n"
			+ "  --no-episodes only list seasons and shows, not every rated episode (table output)\n"
			+ "  --sync-seasons set each fully rated season's Trakt rating to its rounded average;\n"
			+ "                 only previews the changes unless --apply is given\n"
			+ "  --sync-shows   same for shows: fully rated shows get the average of all their episodes\n"
			+ "  --min-complete  sync seasons/shows once this share of episodes is rated, e.g. 0.8 or 80%\n"
			+ "                  (default 1 = every episode)\n"
			+ "  --apply    really write the ratings to Trakt (needs --sync-seasons or --sync-shows)\n"
			+ "  --check    verify the configuration and login, show the Trakt account, then exit\n"
			+ "  --help     show this help";

	public Format format = Format.TABLE;
	public boolean episodes = true;
	public boolean syncSeasons;
	public boolean syncShows;
	public double minComplete = 1.0;
	public boolean apply;
	public String show; // title filter, null for all shows
	public boolean check;
	public boolean help;

	public static Options parse(String[] args) {
		Options options = new Options();
		for (int i = 0; i < args.length; i++) {
			String arg = args[i];
			if (arg.equals("--help") || arg.equals("-h")) {
				options.help = true;
			} else if (arg.equals("--check")) {
				options.check = true;
			} else if (arg.equals("--episodes")) {
				options.episodes = true;
			} else if (arg.equals("--sync-seasons")) {
				options.syncSeasons = true;
			} else if (arg.equals("--sync-shows")) {
				options.syncShows = true;
			} else if (arg.equals("--apply")) {
				options.apply = true;
			} else if (arg.equals("--no-episodes")) {
				options.episodes = false;
			} else if (arg.equals("--show") || arg.startsWith("--show=")) {
				if (arg.contains("=")) {
					options.show = arg.substring(arg.indexOf('=') + 1);
				} else if (i + 1 < args.length) {
					options.show = args[++i];
				} else {
					throw new IllegalArgumentException("--show needs a title");
				}
				if (options.show.isBlank()) {
					throw new IllegalArgumentException("--show needs a title");
				}
			} else if (arg.equals("--min-complete") || arg.startsWith("--min-complete=")) {
				String value;
				if (arg.contains("=")) {
					value = arg.substring(arg.indexOf('=') + 1);
				} else if (i + 1 < args.length) {
					value = args[++i];
				} else {
					throw new IllegalArgumentException("--min-complete needs a value like 0.8 or 80%");
				}
				options.minComplete = parseFraction(value);
			} else if (arg.equals("--format") || arg.startsWith("--format=")) {
				String value;
				if (arg.contains("=")) {
					value = arg.substring(arg.indexOf('=') + 1);
				} else if (i + 1 < args.length) {
					value = args[++i];
				} else {
					throw new IllegalArgumentException("--format needs a value (table or json)");
				}
				try {
					options.format = Format.valueOf(value.toUpperCase(Locale.ROOT));
				} catch (IllegalArgumentException e) {
					throw new IllegalArgumentException("Unknown format '" + value + "' (use table or json)");
				}
			} else {
				throw new IllegalArgumentException("Unknown option '" + arg + "'");
			}
		}
		if (options.apply && !options.syncSeasons && !options.syncShows) {
			throw new IllegalArgumentException("--apply only works together with --sync-seasons or --sync-shows");
		}
		return options;
	}

	/** "0.8" or "80%" -> 0.8; must be above 0 and at most 1. */
	static double parseFraction(String value) {
		try {
			String text = value.trim();
			double fraction = text.endsWith("%") ? Double.parseDouble(text.substring(0, text.length() - 1)) / 100
					: Double.parseDouble(text);
			if (fraction > 0 && fraction <= 1) {
				return fraction;
			}
		} catch (NumberFormatException e) {
			// fall through
		}
		throw new IllegalArgumentException("Invalid --min-complete '" + value + "' (use a value above 0 up to 1, or e.g. 80%)");
	}

	public ReportFormatter formatter() {
		return format == Format.JSON ? new JsonFormatter() : new TableFormatter(episodes);
	}
}
