package nl.jessebrand.aoc.aoc2026;

import static nl.jessebrand.aoc.Utils.out;
import static nl.jessebrand.aoc.Utils.readFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.IntStream;

public class D08 {

	public static void main(final String[] args) throws IOException {
		solve("2026/d08ex");
		solve("2026/d08");
	}

	private static void solve(final String file) throws IOException {
		final List<String> lines = readFile(file);
		final String seed = lines.get(0).split(" ")[1];
		final long start = Integer.parseInt(lines.get(1).split(" ")[2]);
		final long length = Integer.parseInt(lines.get(2).split(" ")[2]);
		out("%s %d %d", seed, start, length);
		out("1: %s", solve(seed, start, length));
		out("2: %s", solve(seed, start + 100000000000000L, length));
	}

	private static String solve(String seed, long start, long length) {
		final StringBuilder sb = new StringBuilder();
		for (int i = 0; i < length; i++) {
			final long loc = i + start;
			final char c = findCharAt(seed, loc);
			out(c);
			sb.append(c);
		}
		return sb.toString();
	}

	private static char findCharAt(final String seed, long loc) {
		
		final Group g = findGroup(loc, seed.length());
		final int group = g.size();
		final long start = g.startPos();
		final long prevGroup = start - group;
		final long pos = loc - prevGroup;
		out("char %d is group %d (%d-%d) char %d(i1)", loc, group, prevGroup, start - 1, pos);
		if (group == 0) {
			return seed.charAt((int) pos - 1);
		}
//		return 0;
		return findCharAt(seed, group - 1 + (group - pos + 1));
	}

	private static Group findGroup(final long loc, final int seedLength) {
		long curEnd = seedLength;
		int nextInc = 1;
		while (curEnd < loc) {
			curEnd += nextInc;
			nextInc++;
		}
		return new Group(nextInc == 1 ? 0 : curEnd, nextInc - 1);
	}

	private static record Group(long startPos, int size) {}
}

// 1: dthdmkthbqmktvth
// 2: qtktvdbqmkhtvdbq
