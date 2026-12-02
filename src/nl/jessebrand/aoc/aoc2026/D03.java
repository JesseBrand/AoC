package nl.jessebrand.aoc.aoc2026;

import static nl.jessebrand.aoc.Utils.*;

import java.io.IOException;
import java.util.List;

public class D03 {

	public static void main(final String[] args) throws IOException {
		solve("2026/d03ex");
		solve("2026/d03");
	}

	private static void solve(final String file) throws IOException {
		final List<Integer> lines = readFileInts(file);
		out(lines);
	}
}
