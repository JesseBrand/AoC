package nl.jessebrand.aoc.aoc2026;

import static nl.jessebrand.aoc.Utils.*;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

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
		out("%s:\n pt1: %d\n pt2: %d", lines, findSquares(grid), findRotatedSquares(grid));
	}

	private static int findSquares(final Grid<Boolean> grid) {
		int total = 0;
		final int width = grid.getWidth();
		final int height = grid.getHeight();
		for (int y = 0; y < height - 1; y++) {
			for (int x = 0; x < width - 1; x++) {
				// x,y = start point
				for (int w = 1; x + w < width && y + w < height; w++) { 
					if (isSquare(grid, x, y, w)) {
						total++;
					}
				}
			}
		}
		return total;
	}


	private static int findRotatedSquares(final Grid<Boolean> grid) {
		int total = 0;
		final int width = grid.getWidth();
		final int height = grid.getHeight();
		for (int y = 0; y < height - 1; y++) {
			for (int x = 0; x < width - 1; x++) {
				// x,y = start point
				if (!grid.get(x, y)) {
					continue;
				}
				for (int w = 1; x + w < width; w++) {
					for (int u = 0; y + u < height; u++) {
						if (w + u == 0) {
							continue;
						}
						if (isRotatedSquare(grid, x, y, w, u)) {
							total++;
						}
					}
				}
			}
		}
		return total;
	}

	private static boolean isSquare(final Grid<Boolean> grid, final int x, final int y, final int w) {
		return grid.get(x, y)
				&& grid.get(x + w, y)
				&& grid.get(x, y + w)
				&& grid.get(x + w, y + w);
	}

	private static boolean isRotatedSquare(final Grid<Boolean> grid, final int x, final int y, final int w, final int u) {
		return grid.get(x, y)
				&& grid.getOr(x + w, y + u, false)
				&& grid.getOr(x + w - u, y + w + u, false)
				&& grid.getOr(x - u, y + w, false);
	}
}

// 1: 364
// 2: 1594
