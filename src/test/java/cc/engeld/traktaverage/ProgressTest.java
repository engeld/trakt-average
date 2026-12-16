package cc.engeld.traktaverage;

import static org.junit.Assert.assertEquals;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.junit.Test;

public class ProgressTest {
	private static String run(boolean live) throws Exception {
		ByteArrayOutputStream buffer = new ByteArrayOutputStream();
		PrintStream out = new PrintStream(buffer, true, "UTF-8");
		Progress progress = new Progress(out, live, "Loading", 2);
		progress.tick();
		progress.tick();
		progress.finish();
		return new String(buffer.toByteArray(), StandardCharsets.UTF_8).replace(System.lineSeparator(), "\n");
	}

	@Test
	public void terminalUpdatesTheLineInPlace() throws Exception {
		assertEquals("\rLoading: 1/2\rLoading: 2/2\n", run(true));
	}

	@Test
	public void redirectedOutputGetsTwoPlainLines() throws Exception {
		assertEquals("Loading (2)...\nLoading: done\n", run(false));
	}
}
