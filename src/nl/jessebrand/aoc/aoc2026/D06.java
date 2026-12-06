package nl.jessebrand.aoc.aoc2026;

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

import nl.jessebrand.aoc.Grid;
import nl.jessebrand.aoc.Point;

public class D06 {

	public static void main(final String[] args) throws IOException {
		solve("2026/d06ex", new Point(11, 20), new Point(10, 22), new Point(12, 20), 7);
		solve("2026/d06", new Point(47, 30), new Point(29, 59), new Point(56, 35), 2026);
	}

	private static void solve(final String file, final Point p1, final Point p2, final Point p3, final int pt2Search) throws IOException {
		final List<String> lines = readFile(file);
//		out(lines);
		final Map<Integer, Set<Integer>> conns = parseConnections(lines);
//		out(conns);
		final int connCount = conns.keySet().stream().mapToInt(i -> conns.get(i).size()).sum() / 2;
		final int lightCount = conns.keySet().size();
		out("%d connections, %d lights, square of size %d", connCount, lightCount, (int) Math.sqrt(lightCount));
		final Map<Integer, Integer> depths = calcDepths(conns);
		out(depths);
		final int max = depths.values().stream().mapToInt(i -> i).max().getAsInt();
		out("1: %d", depths.entrySet().stream().filter(e -> e.getValue() == max).findFirst().get().getKey());
		final Grid<Integer> grid = buildGrid(conns);
		out(grid.toString(i -> i + "\t"));
		out("2: %s", tryOrientations(grid, p1, p2, p3, pt2Search));
	}

	private static Point tryOrientations(Grid<Integer> origGrid, Point p1, Point p2, Point p3, int pt2Search) {
		Grid<Integer> grid = origGrid;
		Point result = trySolution(grid, p1, p2, p3, pt2Search);
		for (int i = 0; i < 3; i++) {
			if (result == null) {
				grid = grid.rotateClockwise();
				result = trySolution(grid, p1, p2, p3, pt2Search);
			}
		}
		if (result == null) {
			grid = grid.flipX();
			result = trySolution(grid, p1, p2, p3, pt2Search);
		}
		for (int i = 0; i < 3; i++) {
			if (result == null) {
				grid = grid.rotateClockwise();
				result = trySolution(grid, p1, p2, p3, pt2Search);
			}
		}
		if (result == null) {
			throw new IllegalStateException("No solution found!");
		}
		return result;
	}

	private static Point trySolution(Grid<Integer> grid, Point p1, Point p2, Point p3, int pt2Search) {
		final Point realP1 = grid.find(1);
		final int xInc = p1.x() - realP1.x();
		final int yInc = p1.y() - realP1.y();
		final Point realP2 = grid.find(2);
		final Point realP3 = grid.find(3);
		if (realP2.x() + xInc != p2.x()
				|| realP2.y() + yInc != p2.y()
				|| realP3.x() + xInc != p3.x()
				|| realP3.y() + yInc != p3.y()) {
			return null;
		}
		final Point result = grid.find(pt2Search);
		return new Point(result.x() + xInc, result.y() + yInc);
	}

	private static Grid<Integer> buildGrid(final Map<Integer, Set<Integer>> conns) {
		final int size = (int) Math.sqrt(conns.keySet().size());
		final Grid<Integer> grid = new Grid<Integer>(size, size, 0);
		// find first corner and put it top-left
		final Set<Integer> remaining = new HashSet<>(conns.keySet());
		for (int y = 0; y < size; y++) {
			for (int x = 0; x < size; x++) {
				int val = 0;
				if (y == 0) {
					if (x == 0) {
						val = remaining.stream().filter(i -> conns.get(i).size() == 2).findFirst().get();
					} else {
						int left = grid.get(x - 1, y);
						val = remaining.stream().filter(i -> conns.get(i).contains(left)).filter(i -> conns.get(i).size() < 4).findFirst().get();
					}
				} else if (x == 0) {
					int up = grid.get(x, y - 1);
					val = remaining.stream().filter(i -> conns.get(i).contains(up)).filter(i -> conns.get(i).size() < 4).findFirst().get();
				} else {
					int left = grid.get(x - 1, y);
					int up = grid.get(x, y - 1);
					val = remaining.stream().filter(i -> conns.get(i).contains(up)).filter(i -> conns.get(i).contains(left)).findFirst().get();
				}
				grid.set(x, y, val);
				remaining.remove(val);
			}
		}
		return grid;
	}

	private static Map<Integer, Integer> calcDepths(final Map<Integer, Set<Integer>> conns) {
		final Map<Integer, Integer> result = new HashMap<>();
		int nextDepth = 2;
		Set<Integer> curSet = conns.keySet().stream().filter(i -> conns.get(i).size() == 2).map(i -> {result.put(i, 1);return i;}).collect(Collectors.toSet());
		while (!curSet.isEmpty()) {
			final Set<Integer> nextSet = new HashSet<>();
			final int depth = nextDepth;
			for (int cur : curSet) {
				conns.keySet().stream().filter(i -> !result.containsKey(i)).filter(i -> conns.get(i).contains(cur)).forEach(i -> {
					result.put(i, depth);
					nextSet.add(i);
				});
			}
			curSet = nextSet;
			nextDepth++;
		}
		return result;
	}

	private static Map<Integer, Set<Integer>> parseConnections(final List<String> lines) {
		final Map<Integer, Set<Integer>> input = new HashMap<>();
		lines.stream().forEach(line -> {
			String[] split = line.split("-");
			final int key = Integer.parseInt(split[0]);
			final Set<Integer> values = Arrays.stream(split[1].split(",")).map(s -> Integer.parseInt(s)).collect(Collectors.toSet());
			input.put(key, values);
		});
		final Map<Integer, Set<Integer>> result = new HashMap<>(input);
		for (final int key : input.keySet()) {
			for (final int value : input.get(key)) {
				if (!result.containsKey(value)) {
					result.put(value, new HashSet<>());
				}
				result.get(value).add(key);
			}
		}
		return result;
	}
}
