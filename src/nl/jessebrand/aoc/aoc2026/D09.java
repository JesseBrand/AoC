package nl.jessebrand.aoc.aoc2026;

import static nl.jessebrand.aoc.Utils.assertEquals;

import static nl.jessebrand.aoc.Direction.*;
import static nl.jessebrand.aoc.Utils.buildCharGrid;
import static nl.jessebrand.aoc.Utils.out;
import static nl.jessebrand.aoc.Utils.*;

import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.stream.Collectors;

import nl.jessebrand.aoc.Direction;
import nl.jessebrand.aoc.Grid;
import nl.jessebrand.aoc.Point;

public class D09 {

	private static final Set<Character> OPTIONS = new HashSet<>(Arrays.asList('#', '-', '|', 'F', 'J', '7', 'L'));

	private static final Map<Direction, Set<Character>> CS_BY_DIR = new HashMap<>() {{
		put(WEST, asSet('-', 'J', '7'));
		put(EAST, asSet('-', 'F', 'L'));
		put(NORTH, asSet('|', 'J', 'L'));
		put(SOUTH, asSet('|', 'F', '7'));
	}};

	private static final Map<Direction, Set<Character>> NOT_CS_BY_DIR = CS_BY_DIR.keySet().stream().collect(Collectors.toMap(d -> d, d -> {
		final Set<Character> result = new HashSet<>(OPTIONS);
		result.removeAll(CS_BY_DIR.get(d.reverse()));
		return result;
	}));

	private static final Map<Character, Set<Direction>> DIRS_BY_C = new HashMap<>() {{
		put('|', asSet(NORTH, SOUTH));
		put('-', asSet(EAST, WEST));
		put('F', asSet(SOUTH, EAST));
		put('7', asSet(WEST, SOUTH));
		put('J', asSet(WEST, NORTH));
		put('L', asSet(NORTH, EAST));
	}};

	public static void main(final String[] args) throws IOException {
		test("""
...#..
......
F...F.
L..7..
......
...#..""", """
F-7#F7
L.....
F..JF.
L..7..
F.....
L-J#LJ""", """
F-7#F7
L7|FJ|
FJLJFJ
L7F7L7
FJ|L7|
L-J#LJ""", 290521, 662985);
		test("""
F-7
|#|
L-J""", 50104);
		solve("2026/d09ex");
		solve("2026/d09");
	}

	private static void solve(final String file) throws IOException {
		final Grid<Character> grid = buildCharGrid(readFile(file));
		solveGrid(grid, D09::solveCellA);
		out("Part 1 result:\n%s", grid.toString(Grid::lineGrid));
		out("1: %d", grid.stream().mapToLong(p -> calculateValue(grid, p)).sum());
		solveGrid(grid, D09::solveCellB);
		out("Part 2 result:\n%s", grid.toString(Grid::lineGrid));
		out("2: %d", grid.stream().mapToLong(p -> calculateValue(grid, p)).sum());
	}

	private static void test(final String input, final String expectedOutput, final String expectedOutput2, final long expectedResult, final long expectedResult2) {
		final Grid<Character> grid = buildCharGrid(Arrays.asList(input.split("\n")));
		out("Input:\n%s", grid.toString(Grid::lineGrid));
		final Grid<Character> expectedGrid = buildCharGrid(Arrays.asList(expectedOutput.split("\n")));
		solveGrid(grid, D09::solveCellA);
		assertEquals(input, expectedGrid, grid);
		test(grid, expectedResult);
		solveGrid(grid, D09::solveCellB);
		final Grid<Character> expectedGrid2 = buildCharGrid(Arrays.asList(expectedOutput2.split("\n")));
		assertEquals(input, expectedGrid2, grid);
		test(grid, expectedResult2);
	}

	private static void test(final String input, final long expectedResult) {
		final Grid<Character> grid = buildCharGrid(Arrays.asList(input.split("\n")));
		test(grid, expectedResult);
	}

	private static void test(final Grid<Character> grid, final long expectedResult) {
		long sum = grid.stream().mapToLong(p -> calculateValue(grid, p)).sum();
		assertEquals(grid.toString(), expectedResult, sum);
		out("%d as expected", sum);
	}

	private static long calculateValue(final Grid<Character> grid, final Point p) {
		final char c = grid.get(p);
		final int result = switch(c) {
		case '|' -> 2;
		case '-' -> 3;
		case 'F' -> 5;
		case '7' -> 7;
		case 'L' -> 11;
		case 'J' -> 13;
		default -> 0;
		};
		if (result == 0) {
			return 0;
		}
		return result * (1 + p.y() + p.x() * 1000);
	}

	private static void solveGrid(final Grid<Character> grid, final BiFunction<Grid<Character>, Point, Character> cellSolver) {
		boolean changed = true;
		while (changed) {
			changed = false;
			for (final Point p : grid) {
				changed = changed || solvePosition(grid, p, cellSolver);
			}
		}
	}

	private static boolean solvePosition(final Grid<Character> grid, final Point p, final BiFunction<Grid<Character>, Point, Character> cellSolver) {
		if (grid.get(p) != '.') {
			return false;
		}
		final char target = cellSolver.apply(grid, p);
		if (target != '.') {
			grid.set(p, target);
			return true;
		}
		return false;
	}

	private static char solveCellA(final Grid<Character> grid, final Point p) {
		final Set<Character> options = solveCell(grid, p);
		if (options.size() == 1) {
			return options.iterator().next();
		}
		return '.';
	}

	private static char solveCellB(final Grid<Character> grid, final Point p) {
		Set<Character> options = solveCell(grid, p);
		if (options.size() == 1) {
			return options.iterator().next();
		}
		out("Options at %s: %s", p, options);
		if (options.size() != 2) {
			return '.';
		}
		options = options.stream().filter(o -> {
			Direction d = DIRS_BY_C.get(o).stream().filter(dO -> grid.get(dO.apply(p)) == '.').findFirst().get();
			final Set<Character> connOptions = CS_BY_DIR.get(d.reverse());
			final Point nextP = d.apply(p);
			final Set<Character> cOptions = solveCell(grid, nextP);
			cOptions.retainAll(connOptions);
			out(" options for %s %c %s to %s: %s", p, o, d, nextP, cOptions);
			if (cOptions.size() == 0) {
				out("  empty results");
				return false;
			}
			if (cOptions.size() != 1) {
				out("  skipping size %d for now", cOptions.size());
				return true;
			}
			final char nextChar = cOptions.iterator().next();
			if (isConnected(grid, getOtherDirection(o, d).apply(p), getOtherDirection(nextChar, d.reverse()).apply(nextP))) {
				out(" so skip %s at %s", o, p);
				return false;
			}
			return true;
		}).collect(Collectors.toSet());
		if (options.size() == 1) {
			out(" 1 remaining: %s", options.iterator().next());
			return options.iterator().next();
		}
		out("  still no solution at %s: %s", p, options);
		return '.';
	}

	private static boolean isConnected(final Grid<Character> grid, final Point p1, final Point p2) {
		Point curPoint = p1;
		Direction nextDir = DIRS_BY_C.get(grid.get(p1)).stream().filter(d -> grid.get(d.apply(p1)) != '.').findFirst().orElse(null);
		if (nextDir == null) {
			// point has no connected neighbour, thus unconnected
			return false;
		}
		while (true) {
			curPoint = nextDir.apply(curPoint);
			if (curPoint.equals(p2)) {
				out("  %s and %s ARE connected", p1, p2);
				return true;
			}
			final char c = grid.get(curPoint);
			if (c == '.') {
				out("  %s and %s are NOT connected", p1, p2);
				return false;
			}
			nextDir = getOtherDirection(c, nextDir.reverse());
		}
	}

	private static Direction getOtherDirection(final Character c, final Direction d) {
		return DIRS_BY_C.get(c).stream().filter(d1 -> d1 != d).findFirst().get();
	}

	private static Set<Character> solveCell(final Grid<Character> grid, final Point p) {
		final Set<Character> options = new HashSet<>(OPTIONS);
		options.remove('#');
		for (final Direction dir : Direction.values()) {
			final char c = grid.getOr(dir.apply(p), '#');
			if (NOT_CS_BY_DIR.get(dir).contains(c)) {
				options.removeAll(CS_BY_DIR.get(dir));
			}
		}
		for (final Direction dir : Direction.values()) {
			final char c = grid.getOr(dir.reverse().apply(p), '#');
			if (CS_BY_DIR.get(dir).contains(c)) {
				options.retainAll(CS_BY_DIR.get(dir.reverse()));
			}
		}
		return options;
	}
}

// 1: 8068587192
// 2: 8723706570
