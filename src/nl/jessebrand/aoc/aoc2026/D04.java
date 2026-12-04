package nl.jessebrand.aoc.aoc2026;

import static nl.jessebrand.aoc.Utils.out;
import static nl.jessebrand.aoc.Utils.*;

import java.io.IOException;
import java.util.ArrayList;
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
		test(input, expected, findShortestSolution(input));
	}

	private static <T> void test(final String input, final T expected, final T actual) {
		if (!expected.equals(actual)) {
			throw new AssertionError(String.format("Output of %s should be %s but was %s", input, expected, actual));
		}
	}

	private static void solve(final String file) throws IOException {
		final List<String> lines = readFile(file);
//		out(lines);
		out("1: %d", lines.stream().mapToInt(D04::findShortestSolution).sum());
		out("2: %d", findShortestSolution(glue(lines)));
	}

	private static int findShortestSolution(final String line) {
		final int differentChars = findDifferentChars(line);
		if (differentChars <= 1) {
			return 1;
		}
		final String longLine = line + line;
		for (int l = differentChars; l <= line.length(); l++) { // start at min length, increase to max
			out("trying length %d (total length %d)", l, line.length());
			final int curL = l;
			final Optional<String> result = IntStream.range(0, line.length() - 1).parallel().mapToObj(i -> longLine.substring(i, i + curL)).filter(attempt -> matches(line, attempt)).findFirst();
//				out("try %s for %s", attempt, line);
			if (result.isPresent()) {
				out("match: %d (%s in %s)", l, result.get(), line);
				return l;
			}
		}
		return line.length();
	}

	private static boolean matches(final String line, final String attempt) {
		final int l = attempt.length();
		for (int i = 0; i < l; i++) { // start at location 0, move left until only last char in string, so next is at i=1
			boolean result = true;
			String mask = attempt;
			for (int s = -i; s < line.length(); s += l) {
				mask = matchesMask(mask, line, s);
//				out("try match %s in %s at location %d (%s): %b", masked, line, s, linePart, masked != null);
				if (mask == null) {
					result = false;
					break;
				}
			}
			if (result) {
				return result;
			}
		}
		return false;
	}

	private static String matchesMask(final String mask, final String line, final int lineInc) {
		final int l = mask.length();
		String curMask = mask;
		for (int i = 0; i < l; i++) {
			final int lI = i + lineInc;
			if (lI < 0 || lI >= line.length()) {
				continue;
			}
			char mC = curMask.charAt(i);
			char lC = line.charAt(i +  lineInc);
			if (mC == lC || lC == '?') {
				continue;
			}
			if (mC == '?' && lC != '?') {
				curMask = curMask.substring(0, i) + lC + curMask.substring(i + 1);
			} else {
				return null;
			}
		}
		return curMask;
	}

	private static int findDifferentChars(final String line) {
		final List<Character> list = new ArrayList<>();
		for (char c : line.toCharArray()) {
			if (c != '?' && !list.contains(c)) {
				list.add(c);
			}
		}
		return list.size();
	}
}

// 1: 8066
// 2: 1959
