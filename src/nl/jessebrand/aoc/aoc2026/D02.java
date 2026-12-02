package nl.jessebrand.aoc.aoc2026;

import static nl.jessebrand.aoc.Utils.countOccurances;
import static nl.jessebrand.aoc.Utils.out;
import static nl.jessebrand.aoc.Utils.readFileAsLine;
import static nl.jessebrand.aoc.Utils.repeatChar;

import java.io.IOException;

public class D02 {

	private static final String ORDER = "roygbv";
	private static final String ORDER_DISTANCE = "rvbgyo";
	
	public static void main(final String[] args) throws IOException {
		solve("obbvb");
		solve("roygbv");
		solve("vbgyor");
		solve("vvvvvv");
		solve(readFileAsLine("2026/d02"));
		solveB("rybryb");
		solveB("vrvbvg");
		solveB("groovyyoyo");
		solveB("roygbvroygbvroygbv");
		solveB(readFileAsLine("2026/d02"));
	}


	private static void solve(final String input) {
		int last = 0;
		int total = 0;
		for (char c : input.toCharArray()) {
			int next = ORDER.indexOf(c);
			if (next == 0) {
				next += ORDER.length();
			}
			if (next <= last) {
				next += ORDER.length();
			}
			int val = next - last;
			total += val;
//			out("from %c(%d) to %d: %d, now %d", ORDER.charAt(last), last, next, val, total);
			last = next % ORDER.length();
		}
		
		out("%s:\n%d", new String(input), total);
	}


	private static void solveB(final String input) {
		solve(rearrange(input));
	}

	private static String rearrange(final String input) {
		final StringBuilder sb = new StringBuilder();
		for (char c : ORDER_DISTANCE.toCharArray()) {
			sb.append(repeatChar(c, countOccurances(input, c)));
		}
		return sb.toString();
	}
}

// 1: 3798
// 2: 6313

