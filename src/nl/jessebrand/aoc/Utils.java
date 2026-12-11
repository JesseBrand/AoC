package nl.jessebrand.aoc;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import javax.swing.JFrame;
import javax.swing.JPanel;

public class Utils {

	public static class AStarComparator implements Comparator<Path<Point>> {

		private final Point target;

		public AStarComparator(final Point target) {
			this.target = target;
		}
		
		@Override
		public int compare(final Path<Point> p1, final Path<Point> p2) {
			int mh1 = p1.length() + manhDistance(p1.last(), target);
			int mh2 = p2.length() + manhDistance(p2.last(), target);
			if (mh1 != mh2) {
				return Integer.compare(mh1, mh2);
			}
			return p1.last().compareTo(p2.last());
		}
		
	}
	
	public static String glue(List<?> values) {
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < values.size(); i++) {
			sb.append(values.get(i).toString());
		}
		return sb.toString();
	}

	public static String glue(String sep, List<?> values) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < values.size(); i++) {
            if (i > 0) {
                sb.append(sep);
            }
            sb.append(values.get(i).toString());
        }
        return sb.toString();
    }
	
	public static <T> String glue(String sep, T[] values) {
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < values.length; i++) {
			if (i > 0) {
				sb.append(sep);
			}
			sb.append(values[i].toString());
		}
		return sb.toString();
	}

	public static String glue(String sep, int[] values) {
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < values.length; i++) {
			if (i > 0) {
				sb.append(sep);
			}
			sb.append(values[i]);
		}
		return sb.toString();
	}

	public static String glue(String sep, boolean[] values) {
		StringBuilder sb = new StringBuilder();
		for (int i = 0; i < values.length; i++) {
			if (i > 0) {
				sb.append(sep);
			}
			sb.append(values[i]);
		}
		return sb.toString();
	}

	public static String glue(String sep, long[] values) {
    	StringBuilder sb = new StringBuilder();
    	for (int i = 0; i < values.length; i++) {
    		if (i > 0) {
    			sb.append(sep);
    		}
    		sb.append(values[i]);
    	}
    	return sb.toString();
    }

    public static String repeatChar(char c, int amount) {
    	if (amount < 0) {
    		throw new IllegalArgumentException("Cannot repeat " + amount + " times!");
    	}
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < amount; i++) {
            sb.append(c);
        }
        return sb.toString();
    }
    
    public static String padLeft(final String s, final char c, final int length) {
    	if (s.length() >= length) {
    		return s;
    	}
    	return repeatChar(c, length - s.length()) + s;
    }

    public static String padRight(final String s, final char c, final int length) {
    	if (s.length() >= length) {
    		return s;
    	}
    	return s + repeatChar(c, length - s.length());
    }

    public static String repeatString(String s, int amount) {
    	if (amount < 0) {
    		throw new IllegalArgumentException("Cannot repeat " + amount + " times!");
    	}
    	StringBuilder sb = new StringBuilder();
    	for (int i = 0; i < amount; i++) {
    		sb.append(s);
    	}
    	return sb.toString();
    }

	public static String booleansToString(final boolean[] arr, final char t, final char f) {
		final StringBuilder sb = new StringBuilder();
		for (final boolean b : arr) {
			sb.append(b ? t : f);
		}
		return sb.toString();
	}

    // Point Utils
    
    public static Point parsePoint(final String s) {
    	return parsePoint(s, ",");
    }

    public static Point parsePoint(final String s, final String separator) {
    	String[] split = s.split("" + separator);
    	if (split.length != 2) {
    		throw new IllegalStateException("Not a point: " + s);
    	}
    	return toPoint(split[0], split[1]);
    }

    public static Point toPoint(String x, String y) {
    	return new Point(Integer.parseInt(x), Integer.parseInt(y));
    }
    
    public static Point[] parsePoints(final String[] ss) {
    	return parsePoints(ss, ',');
    }

	public static Point[] parsePoints(final String[] ss, final char separator) {
		Point[] points = new Point[ss.length];
		for (int i = 0; i < ss.length; i++) {
			points[i] = parsePoint(ss[i]);
		}
		return points;
    }
	
	public static List<Point> parsePoints(final List<String> ss, final String separator) {
		return ss.stream().map(s -> parsePoint(s, separator)).toList();
	}
  
    public static Point3 parsePoint3(String s) {
    	String[] split = s.split(",");
    	if (split.length != 3) {
    		throw new IllegalStateException("Not a point3: " + s);
    	}
    	return parsePoint3(split[0], split[1], split[2]);
    }

    public static Point3 parsePoint3(String x, String y, String z) {
    	return new Point3(Integer.parseInt(x), Integer.parseInt(y), Integer.parseInt(z));
    }

    public static List<Point3> parsePoint3s(List<String> ss) {
    	return parsePoint3s(ss.toArray(new String[0]));
    }
    
    public static List<Point3> parsePoint3s(String[] ss) {
    	List<Point3> points = new ArrayList<>(ss.length);
    	for (int i = 0; i < ss.length; i++) {
    		points.add(parsePoint3(ss[i]));
    	}
    	return points;
    }
    
    public static List<String> readFile(final String filename) throws IOException {
	    BufferedReader reader = Files.newBufferedReader(Paths.get("resources/" + filename + ".txt"));
	    final List<String> result = new ArrayList<>();
    	String line = null;
        while((line = reader.readLine()) != null) {
        	result.add(line);
        }
        return result;
    }

    public static List<List<String>> readFileSplitByEmptyLines(final String filename) throws IOException {
    	final List<List<String>> result = new ArrayList<>();
    	List<String> cur = new ArrayList<>();
    	result.add(cur);
    	for (final String line : readFile(filename)) {
    		if (line.isEmpty()) {
    			cur = new ArrayList<>();
    			result.add(cur);
    		} else {
    			cur.add(line);
    		}
    	}
    	return result;
    }

    public static String readFileAsLine(final String filename) throws IOException {
    	return readFile(filename).get(0);
    }

    /**
     * Comma-separated ints
     */
    public static List<Integer> readFileCSInts(final String filename) throws IOException {
    	return Arrays.stream(readFileAsLine(filename).split(",")).map(s -> Integer.parseInt(s)).toList();
    }

    /**
     * Space-separated
     */
    public static List<String> readFileSS(final String filename) throws IOException {
    	return Arrays.stream(readFileAsLine(filename).split(" ")).toList();
    }

    /**
     * Space-separated ints
     */
    public static List<Integer> readFileSSInts(final String filename) throws IOException {
    	return Arrays.stream(readFileAsLine(filename).split(" ")).map(s -> Integer.parseInt(s)).toList();
    }

    /**
     * As list of ints, one per line
     */
    public static List<Integer> readFileInts(final String filename) throws IOException {
    	return readFile(filename).stream().map(s -> Integer.parseInt(s)).toList();
    }

	public static int calculateMinX(List<Point>... lists) {
		int result = Integer.MAX_VALUE;
		for (List<Point> list : lists) {
			for (Point p : list) {
				result = Math.min(result, p.x());
			}
		}
		return result;
	}

	public static int calculateMaxX(List<Point>... lists) {
		int result = Integer.MIN_VALUE;
		for (List<Point> list : lists) {
			for (Point p : list) {
				result = Math.max(result, p.x());
			}
		}
		return result;
	}

	public static int findMin(final List<Integer> values) {
		int result = Integer.MAX_VALUE;
		for (int i : values) {
			result = Math.min(result, i);
		}
		return result;
	}

	public static int findMax(final List<Integer> values) {
		int result = 0;
		for (int i : values) {
			result = Math.max(result, i);
		}
		return result;
	}

	public static double euclideanDistance(final Point3 p1, final Point3 p2) {
		return Math.sqrt(Math.pow(p1.x() - p2.x(), 2) + Math.pow(p1.y() - p2.y(), 2) + Math.pow(p1.z() - p2.z(), 2));
	}

	public static int manhDistance(Point point1, Point point2) {
		return manhDistance(point1.x(), point1.y(), point2.x(), point2.y());
	}

	public static int manhDistance(Point point1, int x2, int y2) {
		return manhDistance(point1.x(), point1.y(), x2, y2);
	}

	public static int manhDistance(int x1, int y1, int x2, int y2) {
		return Math.max(x1, x2) - Math.min(x1, x2) + Math.max(y1, y2) - Math.min(y1, y2);
	}

	public static long manhDistance(LPoint point1, LPoint point2) {
		return manhDistance(point1.x(), point1.y(), point2.x(), point2.y());
	}

	public static long manhDistance(LPoint point1, long x2, long y2) {
		return manhDistance(point1.x(), point1.y(), x2, y2);
	}

	public static long manhDistance(long x1, long y1, long x2, long y2) {
		return Math.max(x1, x2) - Math.min(x1, x2) + Math.max(y1, y2) - Math.min(y1, y2);
	}
	
	public static int countTotal(int[] values) {
		return Arrays.stream(values).reduce((a, b) -> a + b).getAsInt();
	}

	public static long countTotal(long[] values) {
		return Arrays.stream(values).reduce((a, b) -> a + b).getAsLong();
	}

	public static int countTotal(List<Integer> values) {
		return values.stream().reduce((a, b) -> a + b).get();
	}

	public static Integer nthTriNumber(int i) {
		return i * (i + 1) / 2;
	}

	public static List<String> orderAll(List<String> list) {
		List<String> result = new ArrayList<>(list.size());
		for (final String s : list) {
			result.add(order(s));
		}
		return result;
	}

	public static String order(String s) {
		final char[] chars = s.toCharArray();
		Arrays.sort(chars);
		return new String(chars);
	}

	// Output Utils
	
	public static void out(final String format, final Object...args) {
		System.out.println(String.format(format, args));
	}

	public static void out() {
		System.out.println();
	}

	public static void out(final Object o) {
		System.out.println(o);
	}

	// Collection Utils

	public static <T> Comparator<T> intComparator(final Function<T, Integer> o) {
		return new Comparator<T>() {
			@Override
			public int compare(final T o1, final T o2) {
				return Integer.compare(o.apply(o1), o.apply(o2));
			}
		};
	}
	
	public static <T> Comparator<T> doubleComparator(final Function<T, Double> o) {
		return new Comparator<T>() {
			@Override
			public int compare(final T o1, final T o2) {
				return Double.compare(o.apply(o1), o.apply(o2));
			}
		};
	}

	public static boolean isUniform(final Collection<?> c) {
		final Object first = c.iterator().next();
	    return !c.stream().anyMatch(o -> o != first);
	}

	public static <T> Set<T> set(final Set<T>... sets) {
		return set(Arrays.asList(sets));
	}

	public static <T> Set<T> set(final Collection<Set<T>> sets) {
		return sets.stream().flatMap(Collection::stream).collect(Collectors.toSet());
	}

	public static <T> Set<T> set(final Stream<Collection<T>> stream) {
		return stream.flatMap(Collection::stream).collect(Collectors.toSet());
	}

	public static List<Integer> multiply(List<Integer> ints, int multiplier) {
		return ints.stream().map(i -> i * multiplier).toList();
	}

	public static List<Long> multiply(List<Integer> ints, long multiplier) {
		return ints.stream().map(i -> (long) i * multiplier).toList();
	}
	
	public static <T> void assertEquals(long expected, long value) {
		if (expected != value) {
			throw new AssertionError(String.format("Expected %s but was %s", expected, value));
		}
	}
	
	public static <T> void assertEquals(T expected, T value) {
		if (!expected.equals(value)) {
			throw new AssertionError(String.format("Expected %s but was %s", expected, value));
		}
	}

	public static void assertTrue(boolean condition) {
		if (!condition) {
			throw new AssertionError();
		}
	}

	public static <T extends HasLocation> T findAnyAt(final Collection<T> list, final Point point) {
		return findAnyAt(list, point.x(), point.y());
	}

	public static <T extends HasLocation> T findAnyAt(final Collection<T> list, final int x, final int y) {
		for (final T item : list) {
			if (item.x() == x && item.y() == y) {
				return item;
			}
		}
		return null;
	}

	public static <T extends HasLocation> List<T> findAllAt(final Collection<T> list, final int x, final int y) {
		final List<T> result = new ArrayList<>();
		for (final T item : list) {
			if (item.x() == x && item.y() == y) {
				result.add(item);
			}
		}
		return result;
	}

	public static String substring(final List<String> lines, final int y, final int startX, final int endX) {
		if (y < 0 || y > lines.size()) {
			return "";
		}
		return lines.get(y).substring(startX, endX);
	}

	public static char charAtSafe(final List<String> lines, final int x, final int y) {
		return charAtSafe(lines, x, y, '.');
	}

	public static char charAtSafe(final List<String> lines, final int x, final int y, final char def) {
		if (y < 0 || y >= lines.size()) {
			return def;
		}
		if (x < 0 || x >= lines.get(y).length()) {
			return def;
		}
		return lines.get(y).charAt(x);
	}

	public static List<List<String>> splitOnEmpty(final List<String> lines) {
		final List<List<String>> result = new ArrayList<>();
		List<String> cur = new ArrayList<>();
		result.add(cur);
		for (final String line : lines) {
			if (line.isEmpty()) {
				cur = new ArrayList<>();
				result.add(cur);
			} else {
				cur.add(line);
			}
		}
		return result;
	}

	/**
	 * Standard parse using whitespace as separator.
	 */
	public static List<Integer> parseIntsFromString(final String string) {
		return parseIntsFromString(string, "\s+");
	}

	public static List<Integer> parseIntsFromString(final String string, final String separator) {
		return Arrays.stream(string.trim().split(separator)).map(Integer::parseInt).toList();
	}
	public static List<List<Integer>> parseIntsFromStrings(final List<String> strings) {
		return parseIntsFromStrings(strings, ",");
	}

	public static List<List<Integer>> parseIntsFromStrings(final List<String> strings, final String separator) {
		return strings.stream().map(l -> parseIntsFromString(l, separator)).toList();
	}

	/**
	 * Standard parse using whitespace as separator.
	 */
	public static List<Long> parseLongsFromString(final String string) {
		return parseLongsFromString(string, "\s+");
	}

	public static List<Long> parseLongsFromString(final String string, final String separator) {
		return Arrays.stream(string.trim().split(separator)).map(Long::parseLong).toList();
	}

	public static List<Long> parseLongFromStrings(final List<String> strings) {
		return strings.stream().map(Long::parseLong).toList();
	}

	public static List<Tuple<Long>> parseLongTuplesFromStrings(final List<String> strings) {
		return parseLongsFromStrings(strings, "-").stream().map(r -> new Tuple<Long>(r.get(0), r.get(1))).toList();
	}

	public static List<List<Long>> parseLongsFromStrings(final List<String> strings) {
		return parseLongsFromStrings(strings, ",");
	}

	public static List<List<Long>> parseLongsFromStrings(final List<String> strings, final String separator) {
		return strings.stream().map(l -> parseLongsFromString(l, separator)).toList();
	}

	/**
	 * Separate string on separator1, then handle each as a set using separator2 to split further.
	 */
	public static List<List<Long>> parseLongsFromStrings(final String string, final String separator1, final String separator2) {
		return parseLongsFromStrings(Arrays.asList(string.split(separator1)), separator2);
	}

	public static double[] quadraticFormula(int a, long b, long c) {
		double val1 = (-b - Math.sqrt(b * b - 4 * a * c)) / (2 * a);
		double val2 = (-b + Math.sqrt(b * b - 4 * a * c)) / (2 * a);
		return new double[] {val1, val2};
	}

	public static long calcCommonMultiple(final List<Integer> values) {
		long attempt = findMax(values);
		final List<Integer> others = new ArrayList<>(values);
		others.remove((Integer) (int) attempt);
		while (true) {
			boolean found = true;
			for (int val : others) {
				if (attempt % val != 0) {
					found = false;
					break;
				}
			}
			if (found) {
				return attempt;
			}
			attempt += values.get(0);
		}
	}
	
	public static boolean allEquals(final char[] range, final char expected) {
		for (final char i : range) {
			if (i != expected) {
				return false;
			}
		}
		return true;
	}
	
	public static <T> boolean allEquals(final T[] range, final T expected) {
		for (final T i : range) {
			if (!expected.equals(i)) {
				return false;
			}
		}
		return true;
	}

	public static <T> boolean allEquals(final List<T> range, final T expected) {
		for (final T i : range) {
			if (!expected.equals(i)) {
				return false;
			}
		}
		return true;
	}

	public static boolean allEquals(final List<String> strings, final int i, final char c) {
		for (final String line : strings) {
			if (line.charAt(i) != c) {
				return false;
			}
		}
		return true;
	}

	public static <T> List<T> parseLines(final List<String> lines, final Function<String, T> function) {
		return lines.stream().map(function).collect(Collectors.toList());
	}

	public static List<List<Integer>> parseColumnsAsInts(final List<String> lines) {
		final List<List<Integer>> lineArr = parseLines(lines, Utils::parseIntsFromString);
		final int length = lineArr.get(0).size();
		final List<List<Integer>> result = new ArrayList<>(length);
		for (int i = 0; i < length; i++) {
			result.add(new ArrayList<>());
		}
		for (List<Integer> line : lineArr) {
			for (int i = 0; i < length; i++) {
				result.get(i).add(line.get(i));
			}
		}
		return result;		
	}

	public static int allManhDistances(final List<Point> points) {
		int total = 0;
		for (int i = 0; i < points.size(); i++) {
			final Point p1 = points.get(i);
			for (int j = i + 1; j < points.size(); j++) {
				final Point p2 = points.get(j);
				final int distance = manhDistance(p1, p2);
//				System.out.println(String.format("Shortest from [%d] %d,%d to [%d] %d,%d = %d", points.indexOf(p1) + 1, p1.x(), p1.y(), points.indexOf(p2) + 1, p2.x(), p2.y(), distance));
				total += distance;
			}
		}
		return total;
	}

	public static long allManhDistancesL(final List<LPoint> points) {
		long total = 0;
		for (int i = 0; i < points.size(); i++) {
			final LPoint p1 = points.get(i);
			for (int j = i + 1; j < points.size(); j++) {
				final LPoint p2 = points.get(j);
				final long distance = manhDistance(p1, p2);
//				System.out.println(String.format("Shortest from [%d] %d,%d to [%d] %d,%d = %d", points.indexOf(p1) + 1, p1.x(), p1.y(), points.indexOf(p2) + 1, p2.x(), p2.y(), distance));
				total += distance;
			}
		}
		return total;
	}

	public static <T> long countOccurances(final List<Integer> list, final int i) {
		return list.stream().filter(t -> t == i).count();
	}

	public static <T> long countOccurances(final List<T> list, final T o) {
		return list.stream().filter(t -> t.equals(o)).count();
	}

	public static <T> int countOccurances(final String s, final char c) {
		return (int) s.chars().filter(t -> t == c).count();
	}

	// Grid Utils

	public static Grid<Character> buildCharGrid(final List<String> lines) {
		final Grid<Character> grid = new Grid<>(lines.get(0).length(), lines.size(), "");
		for (int y = 0; y < lines.size(); y++) {
			String line = lines.get(y);
			for (int x = 0; x < line.length(); x++) {
				grid.set(x, y, line.charAt(x));
			}
		}
		return grid;
	}

	public static Grid<Boolean> buildBooleanGrid(final List<String> lines, final char trueChar) {
		final Grid<Boolean> grid = new Grid<>(lines.get(0).length(), lines.size(), false);
		for (int y = 0; y < lines.size(); y++) {
			String line = lines.get(y);
			for (int x = 0; x < line.length(); x++) {
				if (line.charAt(x) == trueChar) {
					grid.set(x, y, true);
				}
			}
		}
		return grid;
	}

	public static Grid<Integer> buildIntGrid(final List<String> lines) {
		final Grid<Integer> grid = new Grid<>(lines.get(0).length(), lines.size(), "");
		for (int y = 0; y < lines.size(); y++) {
			String line = lines.get(y);
			for (int x = 0; x < line.length(); x++) {
				grid.set(x, y, Integer.parseInt(line.substring(x, x + 1)));
			}
		}
		return grid;
	}

	public static <T> List<T> toGridValues(Grid<T> grid, List<Point> points) {
		List<T> result = new ArrayList<>(points.size());
		for (final Point point : points) {
			result.add(grid.get(point.x(), point.y()));
		}
		return result;
	}

	public static <T> void drawPath(final Grid<T> grid, final Point p1, final Point p2, final T value) {
		for (Point p : fromTo(p1, p2)) {
			grid.set(p, value);
		}
	}

	private static List<Point> fromTo(Point gp1, Point gp2) {
		if (gp1.x() == gp2.x()) {
			int yMin = Math.min(gp1.y(), gp2.y());
			int yMax = Math.max(gp1.y(), gp2.y());
			return IntStream.range(yMin, yMax + 1).mapToObj(y -> new Point(gp1.x(), y)).toList();
		}
		if (gp1.y() == gp2.y()) {
			int xMin = Math.min(gp1.x(), gp2.x());
			int xMax = Math.max(gp1.x(), gp2.x());
			return IntStream.range(xMin, xMax + 1).mapToObj(x -> new Point(x, gp1.y())).toList();
		}
		throw new IllegalArgumentException("x and y not matching");
	}

	/**
	 * throws error if not 1
	 */
	public static <T> Point findGridPoint(final Grid<T> grid, final T o) {
		List<Point> result = findGridPoints(grid, o);
		if (result.size() == 0) {
			throw new IllegalStateException("No grid point found: " + o);
		}
		if (result.size() > 1) {
			throw new IllegalStateException("Multiple grid points found: " + result);
		}
		return result.get(0);
	}

	public static <T> List<Point> findGridPoints(final Grid<T> grid, final T o) {
		final List<Point> result = new ArrayList<>();
		for (int x = 0; x < grid.getWidth(); x++) {
			for (int y = 0; y < grid.getHeight(); y++) {
				if (grid.get(x, y) == o) {
					result.add(new Point(x, y));
				}
			}
		}
		return result;
	}

	public static <T> Set<T> findUniqueGridEntries(final Grid<T> grid) {
		final Set<T> result = new HashSet<>();
		for (int x = 0; x < grid.getWidth(); x++) {
			for (int y = 0; y < grid.getHeight(); y++) {
				result.add(grid.get(x, y));
			}
		}
		return result;
	}

	/**
	 * Find character in list of strings
	 */
	public static Point findPoint(List<String> lines, char c) {
		for (int y = 0; y < lines.size(); y++) {
			int x = lines.get(y).indexOf(c);
			if (x != -1) {
				return new Point(x, y);
			}
		}
		return null;
	}

	/**
	 * Only takes into account accessibility from edges.
	 */
	public static void simpleGridfill(final Grid<Boolean> grid) {
		for (int y = 0; y < grid.getHeight(); y++) {
			for (int x = 0; x < grid.getWidth(); x++) {
				if (grid.get(x, y)) {
					continue;
				}
				if (findInYRange(grid, x, 0, y, true) && findInYRange(grid, x, y, grid.getHeight() - 1, true) && findInXRange(grid, y, 0, x, true) && findInXRange(grid, y, x, grid.getWidth() - 1, true)) {
					grid.set(x, y, true);
				}
			}
		}
	}

	public static <T> boolean findInYRange(final Grid<T> grid, final int x, final int yMin, final int yMax, final T value) {
		return IntStream.range(yMin, yMax + 1).filter(y -> grid.get(x, y) == value).findAny().isPresent();
	}

	public static <T> boolean findInXRange(final Grid<T> grid, final int y, final int xMin, final int xMax, final T value) {
		return IntStream.range(xMin, xMax + 1).filter(x -> grid.get(x, y) == value).findAny().isPresent();
	}

	// Point Utils
	
	public static Point applyDirection(final Point p, final Direction dir) {
		return new Point(p.x() + dir.getXInc(), p.y() + dir.getYInc());
	}

	public static Point applyDirectionInverse(final Point p, final Direction dir) {
		return new Point(p.x() - dir.getXInc(), p.y() - dir.getYInc());
	}

	public static List<Point> get4Neighbours(final Point p) {
		return get4Neighbours(p.x(), p.y());
	}

	public static List<Point> get4Neighbours(final int x, final int y) {
		return Arrays.asList(
				new Point(x, y - 1),
				new Point(x + 1, y),
				new Point(x, y + 1),
				new Point(x - 1, y));
	}

	public static List<Point> get8Neighbours(final Point p) {
		return get8Neighbours(p.x(), p.y());
	}
	
	public static List<Point> get8Neighbours(final int x, final int y) {
		return Arrays.asList(
				new Point(x - 1, y - 1),
				new Point(x, y - 1),
				new Point(x + 1, y - 1),
				new Point(x - 1, y),
				new Point(x + 1, y),
				new Point(x - 1, y + 1),
				new Point(x, y + 1),
				new Point(x + 1, y + 1));
	}

	// Tuple Utils

	public static <T> List<Tuple<T>> combinations(final List<T> objects) {
		final List<Tuple<T>> result = new ArrayList<>();
		for (int i = 0; i < objects.size(); i++) {
			for (int j = i + 1; j < objects.size(); j++) {
				result.add(new Tuple<T>(objects.get(i), objects.get(j)));
			}
		}
		return result;
	}

	public static <T> List<List<T>> allCombinations(final List<T> objects) {
		List<List<T>> prev = new ArrayList<>();
		prev.add(new ArrayList<>());
		return allCombinations(prev, objects.get(0), objects.subList(1, objects.size()));
	}

	private static <T> List<List<T>> allCombinations(List<List<T>> prev, T cur, List<T> future) {
		final List<List<T>> result = new ArrayList<>();
		for (final List<T> l : prev) {
			final List<T> a = new ArrayList<>(l);
			a.add(cur);
			result.add(a);
			result.add(l);
		}
		if (future.isEmpty()) {
//			out(result);
			return result;
		}
		return allCombinations(result, future.get(0), future.subList(1, future.size()));
	}

	public static List<Tuple<Long>> union(final List<Tuple<Long>> ranges) {
		final List<Tuple<Long>> result = new ArrayList<>(ranges);
		for (int i = 0; i < result.size(); i++) {
			for (int j = i + 1; j < result.size(); j++) {
				if (overlaps(result.get(i), result.get(j))) {
					result.set(i, merge(result.get(i), result.get(j)));
					result.remove(j);
					j = i;
				}
			}
		}
		return result;
	}

	private static boolean overlaps(final Tuple<Long> r1, final Tuple<Long> r2) {
		return (r1.l1() >= r2.l1() && r1.l1() <= r2.l2())
				|| (r2.l1() >= r1.l1() && r2.l1() <= r1.l2());
	}

	public static boolean contains(final List<Tuple<Long>> ranges, final long l) {
		for (final Tuple<Long> range : ranges) {
			if (l >= range.l1() && l <= range.l2()) {
				return true;
			}
		}
		return false;
	}

	private static Tuple<Long> merge(final Tuple<Long> r1, final Tuple<Long> r2) {
		return new Tuple<Long>(Math.min(r1.l1(), r2.l1()), Math.max(r1.l2(), r2.l2()));
	}

	public static Path<Point> solveAStar(final Grid<Boolean> grid, final Point start, final Point end) {
		final Set<Path<Point>> next = new TreeSet<>(new AStarComparator(end));
		final Map<Point, Path<Point>> register = new HashMap<>();
		final Path<Point> startPath = new Path<Point>(start);
		next.add(startPath);
		register.put(start, startPath);
		while (!next.isEmpty()) {
			final Path<Point> evalPath = next.iterator().next();
			final Point evalPoint = evalPath.last();
//			out("eval %s", evalPoint);
			if (evalPoint.equals(end)) {
				return evalPath;
			}
			get4Neighbours(evalPoint).stream().filter(grid::contains).filter(p -> !grid.get(p)).filter(p -> !register.containsKey(p)).forEach(p -> {
				final Path<Point> nextPath = new Path<Point>(evalPath, p);
				next.add(nextPath);
				register.put(p, nextPath);
			});
			next.remove(evalPath);
		}
		return null;
	}

	public static JFrame visualize(final String title, final int contentWidth, final int contentHeight, final Consumer<Graphics> renderer) {
		final JFrame frame = new JFrame(title);
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		final JPanel panel = new RenderPanel(renderer);
		panel.setPreferredSize(new Dimension(contentWidth, contentHeight));
		
		frame.add(panel);
		frame.setResizable(false);
		frame.setBackground(Color.GRAY);
		frame.pack();
		frame.setLocationRelativeTo(null);
		frame.setVisible(true);
		return frame;
	}

	
	public static void visualize(final String title, final int contentWidth, final int contentHeight, final Consumer<Graphics> renderer, Consumer<Integer> processor, final long msPerFrame) {
		final JFrame frame = visualize(title, contentWidth, contentHeight, renderer);
		new Thread(new VisualiseRunner(frame, processor, msPerFrame)).start();
	}

	public static void visualizeAStar(final String title, final Grid<Boolean> grid, final Path path, final int scale) {
		final AStarRenderer renderer = new AStarRenderer(grid, path, scale);
		visualize(title, grid.getWidth() * scale, grid.getHeight() * scale, renderer::render);
	}

	private static class RenderPanel extends JPanel {
		private final Consumer<Graphics> renderer;

		public RenderPanel(final Consumer<Graphics> renderer) {
			this.renderer = renderer;
		}

		@Override
		public void paint(final Graphics g) {
			renderer.accept(g);
		}
	}


	private static class VisualiseRunner implements Runnable {
		
		private final JFrame frame;
		private final Consumer<Integer> processor;
		private final long msPerFrame;
		
		private int i = 0;
		
		public VisualiseRunner(JFrame frame, final Consumer<Integer> processor, final long msPerFrame) {
			this.frame = frame;
			this.processor = processor;
			this.msPerFrame = msPerFrame;
		}

		@Override
		public void run() {
			while (true) {
				i++;
				processor.accept(i);
				frame.repaint();
				try {
					Thread.sleep(msPerFrame);
				} catch (InterruptedException e) {
					e.printStackTrace();
				}
			}
		}
		
	}

	public static <T> List<Counter<T>> countOccurences(final List<T> lines) {
		final Map<T, Integer> map = new HashMap<>();
		for (final T key : lines) {
			if (map.containsKey(key)) {
				map.put(key, map.get(key) + 1);
			} else {
				map.put(key, 1);
			}
		}
		return toCounters(map);
	}

	private static <T> List<Counter<T>> toCounters(final Map<T, Integer> map) {
		final List<Counter<T>> result = new ArrayList<>();
		for (final T key : map.keySet()) {
			result.add(new Counter<T>(key, map.get(key)));
		}
		Collections.sort(result);
		Collections.reverse(result);
		return result;
	}

	public static final <T> long multiply(final List<T> subList, final Function<T, Integer> f) {
		return subList.stream().map(f).reduce(1, (i, j) -> i * j);
	}

	public static final <T> long sum(final List<T> subList, final Function<T, Integer> f) {
		return subList.stream().map(f).reduce(0, (i, j) -> i + j);
	}

	public static final <T> void assertEquals(final String input, final T expected, final T actual) {
		if (!expected.equals(actual)) {
			String s0 = input;
			if (s0.contains("\n")) {
				if (!s0.startsWith("\n")) {
					s0 = "\n" + s0;
				}
				if (!s0.endsWith("\n")) {
					s0 = s0 + "\n";
				}
			} else {
				s0 += " ";
			}
			String s1 = expected.toString();
			if (s1.contains("\n")) {
				if (!s1.startsWith("\n")) {
					s1 = "\n" + s1;
				}
				if (!s1.endsWith("\n")) {
					s1 = s1 + "\n";
				}
			}
			String s2 = actual.toString();
			if (s2.contains("\n")) {
				if (!s2.startsWith("\n")) {
					s2 = "\n" + s2;
				}
				if (!s2.endsWith("\n")) {
					s2 = s2 + "\n";
				}
			}
			throw new AssertionError(String.format("Output of %sshould be %s but was %s", s0, s1, s2));
		}
	}

	public static final <T> List<List<T>> permutate(final Collection<T> input, final int depth) {
		List<List<T>> result = new ArrayList<>();
		if (depth >= 1) {
			for (final T t: input) {
				final List<T> newList = new ArrayList<>();
				newList.add(t);
				result.add(newList);
			}
		}
		for (int i = 1; i < depth; i++) {
			final List<List<T>> newResult = new ArrayList<>();
			for (final List<T> cur : result) {
				for (final T t : input) {
					final List<T> newList = new ArrayList<>(cur);
					newList.add(t);
					newResult.add(newList);
				}
			}
			result = newResult;
		}
		out(result);
		return result;
	}

	public static final <T> Set<T> asSet(final T... t) {
		return Collections.unmodifiableSet(new HashSet<>(Arrays.asList(t)));
	}
}
