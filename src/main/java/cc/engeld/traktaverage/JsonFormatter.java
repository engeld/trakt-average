package cc.engeld.traktaverage;

import java.util.List;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

public class JsonFormatter implements ReportFormatter {
	private final Gson gson = new GsonBuilder().setPrettyPrinting().serializeNulls().create();

	@Override
	public String format(List<ShowSummary> shows) {
		return gson.toJson(shows) + "\n";
	}
}
