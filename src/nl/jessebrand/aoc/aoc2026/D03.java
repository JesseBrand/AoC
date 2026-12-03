package nl.jessebrand.aoc.aoc2026;

import static nl.jessebrand.aoc.Utils.buildBooleanGrid;
import static nl.jessebrand.aoc.Utils.glue;
import static nl.jessebrand.aoc.Utils.out;
import static nl.jessebrand.aoc.Utils.readFile;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.stream.IntStream;

import nl.jessebrand.aoc.Grid;

public class D03 {

	public static void main(final String[] args) throws IOException {
//		solve("""
//			#.###
//			.##.#
//			##.##
//			.#.#.
//			.##.#""");
//		solve("""
//			#...#
//			.....
//			..#.#
//			.....
//			#.#.#""");
//		solve("""
//			#####
//			#####
//			#####
//			#####
//			#####""");
		solve("""
			#..#..#
			.......
			.......
			#..#..#
			.......
			.......
			#..#..#""");
		solve("""
			..#....
			....#..
			.#....#
			...#...
			#....#.
			..#....
			....#..""");
		solve("""
			#.###
			.##.#
			##.##
			.#.#.
			.##.#""");
		solve("""
			#######
			#######
			#######
			#######
			#######
			#######
			#######""");
		solve(readFile("2026/d03"));
	}

	private static void solve(final String input) throws IOException {
		solve(Arrays.asList(input.split("\\n")));
	}

	private static void solve(final List<String> lines) throws IOException {
		final Grid<Boolean> grid = buildBooleanGrid(lines, '#');
		out("%s\npt1: %d\tpt2: %d\n", glue("\n", lines), findSquares(grid), findRotatedSquares(grid));
	}

	private static int findSquares(final Grid<Boolean> grid) {
		return IntStream.range(0, grid.getHeight()).map(y -> 
			IntStream.range(0, grid.getWidth()).map(x -> 
				(int) IntStream.range(1, grid.getWidth() - x).filter(xInc -> containsSquare(grid, x, y, xInc, 0)).count()
			).sum()
		).sum();
	}


	private static int findRotatedSquares(final Grid<Boolean> grid) {
		return IntStream.range(0, grid.getHeight()).map(y -> 
			IntStream.range(0, grid.getWidth())
					.filter(x -> grid.get(x, y))
					.map(x -> 
				IntStream.range(1, grid.getWidth() - x).map(xInc ->
					(int) IntStream.range(0, grid.getHeight() - y).filter(yInc -> containsSquare(grid, x, y, xInc, yInc)).count()
				).sum()
			).sum()
		).sum();
	}

	private static boolean containsSquare(final Grid<Boolean> grid, final int x, final int y, final int xInc, final int yInc) {
		return grid.get(x, y)
				&& grid.get(x + xInc, y + yInc)
				&& grid.getOr(x + xInc - yInc, y + xInc + yInc, false)
				&& grid.getOr(x - yInc, y + xInc, false);
	}
}

// 1: 364
// 2: 1594
