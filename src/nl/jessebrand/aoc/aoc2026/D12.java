package nl.jessebrand.aoc.aoc2026;

import static nl.jessebrand.aoc.Utils.*;

import java.io.IOException;
import java.util.List;

public class D12 {

	public static void main(final String[] args) throws IOException {
		solve("2026/d12ex");
		solve("2026/d12");
	}

	private static void solve(final String file) throws IOException {
		final List<String> lines = readFile(file);
		out(lines);
	}
}

