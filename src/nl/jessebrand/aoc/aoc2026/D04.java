package nl.jessebrand.aoc.aoc2026;

import static nl.jessebrand.aoc.Utils.out;
import static nl.jessebrand.aoc.Utils.*;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

public class D04 {

	public static void main(final String[] args) throws IOException {
		test("???", 1);
		test("??b?????", 1);
		test("?rv", 2);
		test("rgbrgbrgbr", 3);
		test("??bg?v??", 4);
		test("o??v???y", 5);
		test("rro???g?g?????r???????g???yy?v?o???vb?g???y??v?or????r?o????????r??v?r", 16);
		solve("2026/d04ex");
		solve("2026/d04ex2");
		solve("2026/d04");
	}

	private static void test(final String input, final int expected) {
		assertEquals(input, expected, findShortestSolution(input));
	}

	private static void solve(final String file) throws IOException {
		final List<String> lines = readFile(file);
//		out(lines);
		out("1: %d", lines.stream().mapToInt(D04::findShortestSolution).sum());
		out("2: %d", findShortestSolution(glue(lines)));
	}

	private static int findShortestSolution(final String line) {
		for (int l = 1; l < line.length(); l++) { // start at min length, increase to max
//			out("trying length %d (total length %d)", l, line.length());
			String mask = repeatChar('?', l);
			for (int i = 0; i < line.length(); i += l) { // try adjoined positions from this starting position.
				mask = matchMask(mask, line, i);
				if (mask == null) {
					break;
				}
			}
			if (mask != null) {
				out("match: %d (%s in %s)", l, mask, line);
				return l;
			}
		}
		return line.length();
	}

	private static String matchMask(final String mask, final String line, final int pos) {
		String curMask = mask;
		for (int i = 0; i < mask.length(); i++) {
			final int lI = i + pos;
			if (lI < 0 || lI >= line.length()) {
				continue;
			}
			char mC = curMask.charAt(i);
			char lC = line.charAt(i +  pos);
			if (mC == lC || lC == '?') {
				continue;
			}
			if (mC != '?') {
				return null;
			}
			curMask = curMask.substring(0, i) + lC + curMask.substring(i + 1);
		}
		return curMask;
	}

}

// 1: 8066
// 2: 1959
