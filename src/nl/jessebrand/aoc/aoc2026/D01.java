package nl.jessebrand.aoc.aoc2026;

import static nl.jessebrand.aoc.Utils.countOccurences;
import static nl.jessebrand.aoc.Utils.out;
import static nl.jessebrand.aoc.Utils.readFileInts;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

import nl.jessebrand.aoc.Counter;

public class D01 {

	public static void main(final String[] args) throws IOException {
		solve("2026/d01ex");
		solve("2026/d01");
	}

	private static void solve(final String file) throws IOException {
		final List<Integer> lines = readFileInts(file);
		out(lines);
		final List<Counter<Integer>> counts = countOccurences(lines);
		out(counts);
		out("1: " + counts.get(0).getKey() * counts.get(1).getKey() * counts.get(2).getKey());
		Collections.reverse(counts);
		out("2: " + counts.get(0).getKey() * counts.get(1).getKey() * counts.get(2).getKey());
	}
}
