package nl.jessebrand.aoc.aoc2026;

import static nl.jessebrand.aoc.Utils.*;

import java.io.IOException;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

import nl.jessebrand.aoc.Grid;
import nl.jessebrand.aoc.Point;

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
		int total = 0;
		for (int y = 0; y < grid.getHeight() - 1; y++) {
			for (int x = 0; x < grid.getWidth() - 1; x++) {
				for (int xInc = 1; x + xInc < grid.getWidth() && y + xInc < grid.getHeight(); xInc++) { 
					if (containsSquare(grid, x, y, xInc, 0)) {
						total++;
					}
				}
			}
		}
		return total;
	}


	private static int findRotatedSquares(final Grid<Boolean> grid) {
		int total = 0;
		for (int y = 0; y < grid.getHeight() - 1; y++) {
			for (int x = 0; x < grid.getWidth() - 1; x++) {
				if (!grid.get(x, y)) {
					continue;
				}
				for (int xInc = 1; x + xInc < grid.getWidth(); xInc++) {
					for (int yInc = 0; y + yInc < grid.getHeight(); yInc++) {
						if (containsSquare(grid, x, y, xInc, yInc)) {
							total++;
						}
					}
				}
			}
		}
		return total;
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
