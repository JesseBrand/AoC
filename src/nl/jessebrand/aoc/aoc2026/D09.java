package nl.jessebrand.aoc.aoc2026;

import static nl.jessebrand.aoc.Utils.assertEquals;

import static nl.jessebrand.aoc.Direction.*;
import static nl.jessebrand.aoc.Utils.buildCharGrid;
import static nl.jessebrand.aoc.Utils.out;
import static nl.jessebrand.aoc.Utils.readFile;

import java.io.IOException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import nl.jessebrand.aoc.Direction;
import nl.jessebrand.aoc.Grid;
import nl.jessebrand.aoc.Point;

public class D09 {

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
		final List<String> lines = readFile(file);
//		out(lines);
		final Grid<Character> grid = buildCharGrid(lines);
		solveGridA(grid);
		out("Part 1 result:\n%s", grid.toString(Grid::lineGrid));
		out("1: %d", grid.stream().mapToLong(p -> calculateValue(grid, p)).sum());
		solveGridB(grid);
		out("Part 2 result:\n%s", grid.toString(Grid::lineGrid));
//		out("Connected? %b %b", isConnected(grid, new Point(0,0), new Point(1,0)), isConnected(grid, new Point(0, 0), new Point(0,1)));
		out("2: %d", grid.stream().mapToLong(p -> calculateValue(grid, p)).sum());
	}

	private static void test(final String input, final String expectedOutput, final String expectedOutput2, final long expectedResult, final long expectedResult2) {
		final Grid<Character> grid = buildCharGrid(Arrays.asList(input.split("\n")));
		out("Input:\n%s", grid.toString(Grid::lineGrid));
		final Grid<Character> expectedGrid = buildCharGrid(Arrays.asList(expectedOutput.split("\n")));
//		out("Expected:\n%s", expectedGrid);
		solveGridA(grid);
//		out("Result:\n%s", grid);
		assertEquals(input, expectedGrid, grid);
		test(grid, expectedResult);
		solveGridB(grid);
//		out("Result 2:\n%s", grid);
		final Grid<Character> expectedGrid2 = buildCharGrid(Arrays.asList(expectedOutput2.split("\n")));
		assertEquals(input, expectedGrid2, grid);
		test(grid, expectedResult2);
	}

	private static void test(final String input, long expectedResult) {
		final Grid<Character> grid = buildCharGrid(Arrays.asList(input.split("\n")));
		test(grid, expectedResult);
	}

	private static void test(Grid<Character> grid, long expectedResult) {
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

	private static void solveGridA(final Grid<Character> grid) {
		boolean changed = true;
		while (changed) {
			changed = false;
			for (final Point p : grid) {
				changed = changed || solvePositionA(grid, p);
			}
		}
	}

	private static void solveGridB(final Grid<Character> grid) {
//		out("Solving part 2 for:\n%s", grid.toString(Grid::lineGrid));
		boolean changed = true;
		while (changed) {
			changed = false;
			for (final Point p : grid) {
				changed = changed || solvePositionB(grid, p);
			}
		}
	}

	private static boolean solvePositionA(final Grid<Character> grid, final Point p) {
		if (grid.get(p) != '.') {
			return false;
		}
		final char target = solveCellA(grid, p);
		if (target != '.') {
			grid.set(p, target);
//			out("set %d,%d to %c", x, y, target);
			return true;
		}
		return false;
	}

	private static boolean solvePositionB(final Grid<Character> grid, final Point p) {
		if (grid.get(p) != '.') {
			return false;
		}
		final char target = solveCellB(grid, p);
		if (target != '.') {
			grid.set(p, target);
//			out("set %d,%d to %c", x, y, target);
			return true;
		}
		return false;
	}

	private static final Set<Character> OPTIONS = new HashSet<>(Arrays.asList('-', '|', 'F', 'J', '7', 'L'));

	private static final Map<Direction, List<Character>> CS_BY_DIR = new HashMap<>() {{
		put(WEST, Arrays.asList('-', 'J', '7'));
		put(EAST, Arrays.asList('-', 'F', 'L'));
		put(NORTH, Arrays.asList('|', 'J', 'L'));
		put(SOUTH, Arrays.asList('|', 'F', '7'));
	}};

	private static final Map<Character, List<Direction>> DIRS_BY_C = new HashMap<>() {{
		put('|', Arrays.asList(NORTH, SOUTH));
		put('-', Arrays.asList(EAST, WEST));
		put('F', Arrays.asList(SOUTH, EAST));
		put('7', Arrays.asList(WEST, SOUTH));
		put('J', Arrays.asList(WEST, NORTH));
		put('L', Arrays.asList(NORTH, EAST));
	}};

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
//			final Set<Direction> directions = getDirections(c);
			Direction d = DIRS_BY_C.get(o).stream().filter(dO -> isEmpty(grid, p, dO)).findFirst().get();
			final List<Character> connOptions = CS_BY_DIR.get(d.reverse());
			final Point nextP = d.apply(p);
			final Set<Character> cOptions = solveCell(grid, nextP);
			cOptions.retainAll(connOptions);
			out(" options for %c %s to %s: %s", o, d, nextP, cOptions);
			if (cOptions.size() != 1) {
				out("  skipping size %d for now", cOptions.size());
				return true;
			}
			final char nextChar = cOptions.iterator().next();
			if (isConnected(grid, getOtherDirection(o, d).apply(p), getOtherDirection(nextChar, d.reverse()).apply(nextP))) {
				out(" so skip %s", o);
				return false;
			}
			return true;
		}).collect(Collectors.toSet());
		if (options.size() == 1) {
			out(" 1 remaining: %s", options.iterator().next());
			return options.iterator().next();
		}
		out("still no solution at %s: %s", p, options);
		return '.';
	}

	private static boolean isConnected(final Grid<Character> grid, final Point p1, final Point p2) {
		out("Checking to see is %s and %s are connected", p1, p2);
		Point curPoint = p1;
		Direction nextDir = DIRS_BY_C.get(grid.get(p1)).stream().filter(d -> grid.get(d.apply(p1)) != '.').findFirst().orElse(null);
		if (nextDir == null) {
			// point has no neighbour, thus unconnected
			return false;
		}
		while (true) {
			curPoint = nextDir.apply(curPoint);
			if (curPoint.equals(p2)) {
				out("%s and %s ARE connected", p1, p2);
				return true;
			}
			final char c = grid.get(curPoint);
			if (c == '.') {
				out("%s and %s are NOT connected", p1, p2);
				return false;
			}
			nextDir = getOtherDirection(c, nextDir.reverse());
		}
	}

	private static Direction getOtherDirection(final Character c, final Direction d) {
		return DIRS_BY_C.get(c).stream().filter(d1 -> d1 != d).findFirst().get();
	}

	private static boolean isEmpty(Grid<Character> grid, Point p, Direction d) {
		return grid.get(d.apply(p)) == '.';
	}

	private static Set<Character> solveCell(final Grid<Character> grid, final Point p) {
		final int x = p.x();
		final int y = p.y();
		final char west = grid.getOr(x - 1, y, '#');
		final char east = grid.getOr(x + 1, y, '#');
		final char north = grid.getOr(x, y - 1, '#');
		final char south  = grid.getOr(x, y + 1, '#');
		
		final Set<Character> options = new HashSet<>(OPTIONS);
		if (west == '#' || west == '|' || west == 'J' || west == '7') {
			options.removeAll(CS_BY_DIR.get(WEST));
		}
		if (east == '#' || east == '|' || east == 'F' || east == 'L') {
			options.removeAll(CS_BY_DIR.get(EAST));
		}
		if (north == '#' || north == '-' || north == 'L' || north == 'J') {
			options.removeAll(CS_BY_DIR.get(NORTH));
		}
		if (south == '#' || south == '-' || south == 'F' || south == '7') {
			options.removeAll(CS_BY_DIR.get(SOUTH));
		}
		if (CS_BY_DIR.get(EAST).contains(west)) {
			options.retainAll(CS_BY_DIR.get(WEST));
		}
		if (CS_BY_DIR.get(WEST).contains(east)) {
			options.retainAll(CS_BY_DIR.get(EAST));
		}
		if (CS_BY_DIR.get(NORTH).contains(south)) {
			options.retainAll(CS_BY_DIR.get(SOUTH));
		}
		if (CS_BY_DIR.get(SOUTH).contains(north)) {
			options.retainAll(CS_BY_DIR.get(NORTH));
		}
		return options;
	}
}

// 2: 8723706570
