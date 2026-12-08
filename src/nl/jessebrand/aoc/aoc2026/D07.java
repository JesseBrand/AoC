package nl.jessebrand.aoc.aoc2026;

import static nl.jessebrand.aoc.Utils.out;
import static nl.jessebrand.aoc.Utils.*;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import nl.jessebrand.aoc.Point;

public class D07 {

	private static final String SHOVEL = "SHOVEL";
	private static final String X = "X";


	public static void main(final String[] args) throws IOException {
//		solve("2026/d07ex");
		solve("2026/d07");
	}

	private static void solve(final String file) throws IOException {
		final List<String> lines = readFile(file);
//		out(lines);
		final List<Clue> clues = new ArrayList<>(parseClues(lines));
		out("Clues (%d): %s", clues.size(), clues);
		out("Clue Types: %s", clues.stream().map(c -> c.getClass()).distinct().map(cl -> String.format("%s (%d)", cl.getSimpleName(), clues.stream().filter(c -> c.getClass() == cl).count())).toList());
		Map<String, Point> result = new HashMap<>();
		int prevSize = 0;
		while (!clues.isEmpty()) {
			if (clues.size() == prevSize) {
				out("Stuck, aborting");
				out("Remaining clues (%d): %s", clues.size(), clues);
				out("Remaining types: %s", clues.stream().map(c -> c.getClass()).distinct().map(cl -> String.format("%s (%d)", cl.getSimpleName(), clues.stream().filter(c -> c.getClass() == cl).count())).toList());
				break;
			}
			out("Remaining: %d", clues.size());
			prevSize = clues.size();
			final List<Clue> toRemove = new ArrayList<>();
			for (final Clue clue : clues) {
				if (result.containsKey(clue.id())) {
					toRemove.add(clue);
				} else if (clue.canBeResolved(result)) {
//					out("resolving %s", clue);
					result.put(clue.id(), clue.resolve(result));
					toRemove.add(clue);
				}
			}
			clues.removeAll(toRemove);
//			out(result);
		}
		// Combi of RelativeClue and (BetweenClue or MinusClue)
//		for (final Clue c1 : clues) {
//			if (!(c1 instanceof RelativeClue)) {
//				continue;
//			}
//			String ra = ((RelativeClue) c1).id();
//			String rb = ((RelativeClue) c1).relativeTo();
//			for (final Clue c2 : clues) {
//				if (c2 instanceof BetweenClue) {
//					String ba = ((BetweenClue) c2).betweenA();
//					String bb = ((BetweenClue) c2).betweenB();
//					if ((ra.equals(ba) && rb.equals(bb)) || (rb.equals(ba) && ra.equals(bb))) {
//						out("MATCH a!");
//					}
//				}
//				if (c2 instanceof MinusClue) {
//					String mm = ((MinusClue) c2).middle();
//					String mf = ((MinusClue) c2).far();
//					if ((ra.equals(mm) && rb.equals(mf)) || (rb.equals(mf) && ra.equals(mm))) {
//						out("MATCH b!");
//					}
//				}
//			}
//		}
		// combination of 3 clues, with 1 known
		for (final String key : result.keySet()) {
			for (final Clue c1 : clues) {
				final List<String> keys1 = c1.getDependentKeys();
				if (!keys1.contains(key)) {
					continue;
				}
				final Set<String> set = new HashSet<>(keys1);
				for (final Clue c2 : clues) {
					final List<String> keys2 = c2.getDependentKeys();
					if (!keys2.contains(key)) {
						continue;
					}
					set.addAll(keys2);
					set.remove(key);
					l3: for (final Clue c3 : clues) {
						final List<String> keys3 = c2.getDependentKeys();
						if (keys3.contains(key)) {
							continue;
						}
						for (final String setKey : set) {
							if (!keys3.contains(setKey)) {
								continue l3;
							}
						}
						out("MATCH");
					}
				}
			}
		}
		out(result);
		out("1: %s at %s", SHOVEL, result.get(SHOVEL));
		out("2: %s at %s", X, result.get(X));
//		debug(clues, result);
	}

	private static void debug(List<Clue> clues, Map<String, Point> known) {
		out("DEBUG START");
		final List<String> unknown = new ArrayList<>();
		debug(X, clues, known, unknown, 0);
	}

	private static void debug(String key, List<Clue> clues, Map<String, Point> known, List<String> unknown, int indent) {
		if (known.containsKey(key)) {
			out(repeatChar(' ', indent) + key + " is KNOWN: " + known.get(key));
			return;
		}
		boolean ignore = false;
		outer: for (final Clue clue : clues) {
			if (!clue.id().equals(key)) {
				continue;
			}
			for (final String dep : clue.getDependentKeys()) {
				if (unknown.contains(dep)) {
//					out("   '%s' contains %s, returning", clue, dep);
					ignore = true;
					continue outer;
				}
			}
//			if (ignore) {
//				break;
//			}
			unknown.add(key);
			out(repeatChar(' ', indent) + clue);
			for (final String dep : clue.getDependentKeys()) {
				debug(dep, clues, known, unknown, indent + 1);
			}
		}
		if (ignore) {
			out(repeatChar(' ', indent) + key + " is circular reference");
		}
	}

	private static List<Clue> parseClues(List<String> lines) {
		final List<Clue> result = new ArrayList<>();
		for (final String line : lines) {
			final String[] split = line.split(" ");
			if (split[2].equals("at")) {
				result.add(new FixedClue(split[0], toPoint(split[3])));
			} else if (split[3].equals("from")) {
				result.add(new RelativeClue(split[0], toPoint(split[2]), split[4]));
				result.add(new RelativeClue(split[4], toPoint(split[2]).invert(), split[0]));
			} else if (split[2].equals("between")) {
				if (split[3].compareTo(split[5]) < 0) {
					result.add(new BetweenClue(split[0], split[3], split[5]));
				} else {
					result.add(new BetweenClue(split[0], split[5], split[3]));
				}
				result.add(new MinusClue(split[3], split[0], split[5]));
				result.add(new MinusClue(split[5], split[0], split[3]));
			} else {
				throw new IllegalArgumentException(line);
			}
		}
		out("total of %d identifiers", result.stream().map(c -> c.id()).distinct().count());
		final Map<String, Set<String>> duplicates = new HashMap<>();
		result.stream().filter(c1 -> (c1 instanceof BetweenClue)).map(c1 -> (BetweenClue) c1).forEach(c1 -> {
			result.stream().filter(c2 -> (c2 instanceof BetweenClue)).map(c2 -> (BetweenClue) c2)
					.filter(c2 -> {
						if (c1 == c2) {
							return false;
						}
						if (c1.betweenA().equals(c2.betweenA()) && c1.betweenB().equals(c2.betweenB())) {
							return true;
						}
						if (c1.betweenA().equals(c2.betweenB()) && c1.betweenB().equals(c2.betweenA())) {
							return true;
						}
						return false;
					})
					.forEach(c2 -> {
						addDuplicates(duplicates, c1.id(), c2.id());
					});
		});
		result.stream().filter(c1 -> (c1 instanceof MinusClue)).map(c1 -> (MinusClue) c1).forEach(c1 -> {
			result.stream().filter(c2 -> (c2 instanceof MinusClue)).map(c2 -> (MinusClue) c2)
					.filter(c2 -> {
						if (c1 == c2) {
							return false;
						}
						if (c1.middle().equals(c2.middle()) && c1.far().equals(c2.far())) {
							return true;
						}
						return false;
					})
					.forEach(c2 -> {
						addDuplicates(duplicates, c1.id(), c2.id());
					});
		});
		// fix X as primary key
		for (final String key : duplicates.keySet()) {
			if (duplicates.get(key).contains(X)) {
				Set<String> set = duplicates.remove(key);
				set.add(key);
				set.remove(X);
				duplicates.put(X, set);
				break;
			}
		}
		out("Duplicates: %s", duplicates);
		final List<Clue> result2 = result.stream().map(c -> c.replaceAll(duplicates)).distinct().toList();
		out("total of %d identifiers", result2.stream().map(c -> c.id()).distinct().count());
		return result2;
	}

	private static void addDuplicates(Map<String, Set<String>> duplicates, String id1, String id2) {
//		out("%s and %s are same", id1, id2);
		if (duplicates.containsKey(id1)) {
			if (duplicates.containsKey(id2)) {
				Set<String> list2 = duplicates.remove(id2);
				duplicates.get(id1).addAll(list2);
			} else {
				duplicates.get(id1).add(id2);
			}
		} else if (duplicates.containsKey(id2)) {
			duplicates.get(id2).add(id1);
		} else {
			final Set<String> newList = new HashSet<>();
			newList.add(id2);
			duplicates.put(id1, newList);
		}
	}

	private static Point toPoint(final String coor) {
		final String[] split = coor.split(",");
		return new Point(Integer.parseInt(split[0]), Integer.parseInt(split[1]));
	}


	private static String replaceDuplicate(final String origId, final Map<String, Set<String>> duplicates) {
		for (final String key : duplicates.keySet()) {
			if (duplicates.get(key).contains(origId)) {
				return key;
			}
		}
		return origId;
	}

	private static interface Clue {
		public String id();
		public default boolean canBeResolved(Map<String, Point> known) {
			for (final String key : getDependentKeys()) {
				if (!known.containsKey(key)) {
					return false;
				}
			}
			return true;
		}
		public List<String> getInvolvedKeys();
		public List<String> getDependentKeys();
		public Point resolve(Map<String, Point> known);
		public Clue replaceAll(Map<String, Set<String>> duplicates);
	}

	private static record FixedClue(String id, Point p) implements Clue {

		@Override
		public List<String> getInvolvedKeys() {
			return Arrays.asList(id);
		}

		@Override
		public List<String> getDependentKeys() {
			return Collections.emptyList();
		}

		@Override
		public Point resolve(Map<String, Point> known) {
			return p;
		}

		public String toString() {
			return String.format("%s is at %s", id(), p);
		}

		@Override
		public Clue replaceAll(Map<String, Set<String>> duplicates) {
			return new FixedClue(replaceDuplicate(id, duplicates), p);
		}
	}

	private static record RelativeClue(String id, Point p, String relativeTo) implements Clue {

		@Override
		public List<String> getInvolvedKeys() {
			return Arrays.asList(id, relativeTo);
		}

		@Override
		public List<String> getDependentKeys() {
			return Arrays.asList(relativeTo);
		}

		@Override
		public Point resolve(Map<String, Point> known) {
			return known.get(relativeTo).add(p);
		}

		public String toString() {
			return String.format("%s is %s from %s", id(), p, relativeTo);
		}

		@Override
		public Clue replaceAll(Map<String, Set<String>> duplicates) {
			return new RelativeClue(replaceDuplicate(id, duplicates), p, replaceDuplicate(relativeTo, duplicates));
		}
	}

	private static record BetweenClue(String id, String betweenA, String betweenB) implements Clue {

		@Override
		public List<String> getInvolvedKeys() {
			return Arrays.asList(id, betweenA, betweenB);
		}

		@Override
		public List<String> getDependentKeys() {
			return Arrays.asList(betweenA, betweenB);
		}

		@Override
		public Point resolve(Map<String, Point> known) {
			return known.get(betweenA).average(known.get(betweenB));
		}

		public String toString() {
			return String.format("%s is between %s and %s", id(), betweenA, betweenB);
		}

		@Override
		public Clue replaceAll(Map<String, Set<String>> duplicates) {
			return new BetweenClue(replaceDuplicate(id, duplicates), replaceDuplicate(betweenA, duplicates), replaceDuplicate(betweenB, duplicates));
		}
	}

	private static record MinusClue(String id, String middle, String far) implements Clue {

		@Override
		public List<String> getInvolvedKeys() {
			return Arrays.asList(id, middle, far);
		}

		@Override
		public List<String> getDependentKeys() {
			return Arrays.asList(middle, far);
		}

		@Override
		public Point resolve(Map<String, Point> known) {
			final Point x = known.get(middle);
			final Point diff = known.get(far).minus(x);
			return x.minus(diff);
		}

		public String toString() {
			return String.format("%s is extension of %s from %s", id(), middle, far);
		}

		@Override
		public Clue replaceAll(Map<String, Set<String>> duplicates) {
			return new MinusClue(replaceDuplicate(id, duplicates), replaceDuplicate(middle, duplicates), replaceDuplicate(far, duplicates));
		}
	}

}

