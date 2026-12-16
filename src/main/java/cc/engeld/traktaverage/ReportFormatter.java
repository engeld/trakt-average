package cc.engeld.traktaverage;

import java.util.List;

public interface ReportFormatter {
	String format(List<ShowSummary> shows);
}
