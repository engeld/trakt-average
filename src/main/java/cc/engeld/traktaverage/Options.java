package cc.engeld.traktaverage;

import java.util.Locale;

/** Command line options. */
public class Options {
	public enum Format {
		TABLE, JSON
	}

	public static final String USAGE = "Usage: traktaverage [--format table|json] [--no-episodes] [--sync-seasons [--apply]] [--help]\n"
			+ "  --format   output format (default: table)\n"
			+ "  --no-episodes only list seasons and shows, not every rated episode (table output)\n"
			+ "  --sync-seasons set each fully rated season's Trakt rating to its rounded average;\n"
			+ "                 only previews the changes unless --apply is given\n"
			+ "  --apply    really write the ratings to Trakt (needs --sync-seasons)\n"
			+ "  --help     show this help";

	public Format format = Format.TABLE;
	public boolean episodes = true;
	public boolean syncSeasons;
	public boolean apply;
	public boolean help;

	public static Options parse(String[] args) {
		Options options = new Options();
		for (int i = 0; i < args.length; i++) {
			String arg = args[i];
			if (arg.equals("--help") || arg.equals("-h")) {
				options.help = true;
			} else if (arg.equals("--episodes")) {
				options.episodes = true;
			} else if (arg.equals("--sync-seasons")) {
				options.syncSeasons = true;
			} else if (arg.equals("--apply")) {
				options.apply = true;
			} else if (arg.equals("--no-episodes")) {
				options.episodes = false;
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
		if (options.apply && !options.syncSeasons) {
			throw new IllegalArgumentException("--apply only works together with --sync-seasons");
		}
		return options;
	}

	public ReportFormatter formatter() {
		return format == Format.JSON ? new JsonFormatter() : new TableFormatter(episodes);
	}
}
