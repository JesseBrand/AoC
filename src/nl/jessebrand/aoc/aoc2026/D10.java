package nl.jessebrand.aoc.aoc2026;

import static nl.jessebrand.aoc.Utils.allEquals;
import static nl.jessebrand.aoc.Utils.buildBooleanGrid;
import static nl.jessebrand.aoc.Utils.findPoint;
import static nl.jessebrand.aoc.Utils.get4Neighbours;
import static nl.jessebrand.aoc.Utils.out;
import static nl.jessebrand.aoc.Utils.readFileSplitByEmptyLines;
import static nl.jessebrand.aoc.Utils.solveAStar;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.IntStream;

import nl.jessebrand.aoc.Direction;
import nl.jessebrand.aoc.Grid;
import nl.jessebrand.aoc.Path;
import nl.jessebrand.aoc.Point;

public class D10 {

	public static void main(final String[] args) throws IOException {
//		solve("2026/d10ex");
		solve("2026/d10");
	}

	private static void solve(final String file) throws IOException {
		final List<List<String>> lines = readFileSplitByEmptyLines(file);
//		out(lines);
		long result1 = 1;
		long result2 = 1;
		for (final List<String> region : lines) {
			final List<RobotGrid> grids = toGrids(region);
//			out(grids);
			int regionTotal1 = 0;
			for (final RobotGrid grid : grids) {
				regionTotal1 += solveAStar(grid.grid(), grid.robot(), grid.shelter()).length();
			}
			int regionTotal2 = solveMultiAStar(grids.stream().map(g -> g.grid()).toList(), grids.get(0).robot(), grids.get(0).shelter()).length();
			out("region totals: %d\t%d", regionTotal1, regionTotal2);
			result1 *= regionTotal1;
			result2 *= regionTotal2;
		}
		out("1: %d", result1);
		out("2: %d", result2);
	}

	public static Path<Direction> solveMultiAStar(final List<Grid<Boolean>> grids, final Point start, final Point end) {
		final int gridCount = grids.size();

//		final TwoWayMap<List<Point>, Path<Direction>> registry = new TwoWayMap<>();
		final Set<List<Point>> reachedPoints = new HashSet<>();
		final Map<Path<Direction>, List<Point>> pathRegistry = new HashMap<>();

		final MultiComparator comparator = new MultiComparator(pathRegistry, end);
		Set<Path<Direction>> curSet = new TreeSet<>(comparator); 
		
		final Path<Direction> startPath = new Path<Direction>((Direction) null);
		final List<Point> startPoints = repeat(start, gridCount);
		reachedPoints.add(startPoints);
		pathRegistry.put(startPath, startPoints);
		curSet.add(startPath);
		
		// TODO: try and merge curSet and pathRegistry
		
		while (!curSet.isEmpty()) {
			out("Trying all options of length %d (%d)", curSet.iterator().next().length(), curSet.size());
			final Set<Path<Direction>> nextSet = new TreeSet<>(comparator);
			for (final Path<Direction> evalPath : curSet) {
				final List<Point> curPoints = pathRegistry.get(evalPath);
//				out("eval (%d options) (%d)%s at location %s", curSet.size(), evalPath.length(), printPath(evalPath), curPoints);
				for (final Direction direction : Direction.values()) {
					final List<Point> newPoints = IntStream.range(0, gridCount).mapToObj(i -> {
						final Grid<Boolean> grid = grids.get(i);
						final Point curPoint = curPoints.get(i);
						final Point newPoint = direction.apply(curPoint);
						if (grid.get(newPoint)) {
							return curPoint;
						}
						return newPoint;
					}).toList();
					if (reachedPoints.contains(newPoints)) {
						// already a faster-or-equal path to this point combination.
						continue;
					}
					final Path<Direction> newPath = new Path<Direction>(evalPath, direction);
					pathRegistry.put(newPath, newPoints);
					reachedPoints.add(newPoints);
					if (allEquals(newPoints, end)) {
						out("  Is solution in %d: %s", newPath.length(), printPath(newPath));
						return newPath;
						// don't plan further from end, but don't stop, since shorter routes may be found
//						continue;
					}
					nextSet.add(newPath);
//					out("  Added to options: %s, now %d", printPath(newPath), next.size());
				}
				curSet = Collections.unmodifiableSet(nextSet);
			}
		}
		throw new IllegalStateException("No solution!");
	}

	// RRRLDLLDDDDRRDDRRRRUULLLUURRRRDDDD
	// RRRLDLLDDDDRDRDRDRRRUULLUURRRRDDDD

	private static String printPath(Path<Direction> evalPath) {
		final StringBuilder sb = new StringBuilder();
		for (final Direction dir : evalPath) {
			if (dir != null) {
				sb.append(switch(dir) {
				case NORTH -> 'U';
				case SOUTH -> 'D';
				case WEST -> 'L';
				case EAST -> 'R';
				});
			}
		}
		return "[" + sb + "]";
	}

	public static class MultiComparator implements Comparator<Path<Direction>> {

		private final Point target;
		private final Map<Path<Direction>, List<Point>> pathRegistry;

		public MultiComparator(final Map<Path<Direction>, List<Point>> pathRegistry, final Point target) {
			this.pathRegistry = pathRegistry;
			this.target = target;
		}

		@Override
		public int compare(final Path<Direction> path1, final Path<Direction> path2) {
			final int l1 = path1.length();
			final int l2 = path2.length();
//			final int sum1 = l1 +  pathRegistry.get(path1).stream().mapToInt(p -> manhDistance(p, target)).sum();
//			final int sum2 = l2 + pathRegistry.get(path2).stream().mapToInt(p -> manhDistance(p, target)).sum();
//			final int result = Integer.compare(sum1, sum2);
//			if (result != 0) {
//				return result;
//			}
			if (l1 != l2) {
				return Integer.compare(l1, l2);
			}
			return printPath(path1).compareTo(printPath(path2));
		}
	}

//	public static Path<Point> solveAStar(final Grid<Boolean> grid, final Point start, final Point end) {
//		final Set<Path<Point>> next = new TreeSet<>(new AStarComparator(end));
//		final Map<Point, Path<Point>> register = new HashMap<>();
//		final Path<Point> startPath = new Path<Point>(start);
//		next.add(startPath);
//		register.put(start, startPath);
//		while (!next.isEmpty()) {
//			final Path<Point> evalPath = next.iterator().next();
//			final Point evalPoint = evalPath.last();
////			out("eval %s", evalPoint);
//			if (evalPoint.equals(end)) {
//				return evalPath;
//			}
//			get4Neighbours(evalPoint).stream().filter(grid::contains).filter(p -> !grid.get(p)).filter(p -> !register.containsKey(p)).forEach(p -> {
//				final Path<Point> nextPath = new Path<Point>(evalPath, p);
//				next.add(nextPath);
//				register.put(p, nextPath);
//			});
//			next.remove(evalPath);
//		}
//		return null;
//	}


	public static List<List<Point>> get4NeighboursList(final List<Point> list) {
		return list.stream().map(p -> get4Neighbours(p.x(), p.y())).toList();
	}

	private static <T> List<T> repeat(T t, int count) {
		final List<T> result = new ArrayList<>();
		for (int i = 0; i < count; i++) {
			result.add(t);
		}
		return result;
	}

	private static List<RobotGrid> toGrids(List<String> region) {
		final List<RobotGrid> result = new ArrayList<>();
		for (final List<String> subregion : splitRegions(region)) {
			final Point robot = findPoint(subregion, '@');
			final Point shelter = findPoint(subregion, 'S');
			final Grid<Boolean> grid = buildBooleanGrid(subregion, '#');
			result.add(new RobotGrid(grid, robot, shelter));
		}
		return result;
	}

	private static List<List<String>> splitRegions(List<String> region) {
		final List<List<String>> result = new ArrayList<>();
		int start = 0;
		for (int i = 1; i < region.get(0).length(); i++) {
			if (allEquals(region, i, '#')) {
				result.add(substrings(region, start, i + 1));
				start = i;
			}
		}
		return result;
	}

	private static List<String> substrings(final List<String> strings, final int start, final int end) {
		return strings.stream().map(s -> s.substring(start, end)).toList();
	}

	private static record RobotGrid(Grid<Boolean> grid, Point robot, Point shelter) {
		@Override
		public String toString() {
			return String.format("REGION\nRobot start: %s\nShelter: %s\n%s", robot, shelter, grid);
		}
	}

}

// 11424

// 1: 35693199360
