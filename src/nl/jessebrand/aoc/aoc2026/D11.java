package nl.jessebrand.aoc.aoc2026;

import static nl.jessebrand.aoc.Utils.out;
import static nl.jessebrand.aoc.Utils.readFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.stream.Collectors;

public class D11 {

	public static void main(final String[] args) throws IOException {
		solve("2026/d11ex");
		solve("2026/d11");
	}

	private static void solve(final String file) throws IOException {
		final List<String> lines = readFile(file);
		out(lines);
		final List<Instruction> instructions = parse(lines);
		out("1: " + execute(instructions, 2026));
		out("2: " + executeReverse(instructions, 2026));
	}

	private static long execute(final List<Instruction> instructions, long in) {
		for (final Instruction instruction : instructions) {
			in = instruction.run(in);
		}
		return in;
	}

	private static long executeReverse(final List<Instruction> instructions, long expected) {
		final List<Instruction> reverse = new ArrayList<>(instructions);
		Collections.reverse(reverse);
		// TODO: Back to BFS, but utilize ranges
		return executeReverseInstruction(reverse, 0, expected);
	}
	
	private static long executeReverseInstruction(List<Instruction> instructions, int i, long out) {
		final Instruction instruction = instructions.get(i);
		final List<Long> result = instruction.runReverse(out);
		if (i < instructions.size() - 1) {
			return result.stream().mapToLong(l -> executeReverseInstruction(instructions, i + 1, l)).sum();
		}
		return result.size();
	}

	private static long executeReverseOld(final List<Instruction> instructions, long expected) {
		final List<Instruction> reverse = new ArrayList<>(instructions);
		Collections.reverse(reverse);
		Set<Long> results = new HashSet<>();
		results.add(expected);
		for (final Instruction instruction : reverse) {
			results = results.stream().map(out -> instruction.runReverse(out)).flatMap(List::stream).collect(Collectors.toSet());
		}
		out(results);
		return results.size();
	}

	private static List<Instruction> parse(List<String> lines) {
		return lines.stream().map(line -> {
			final String[] split = line.split(" ");
			final Function<Long, Long> runner;
			final Function<Long, Long> reverseRunner;
			if (split[3].equals("+")) {
				if (split[2].equals("acc")) { // acc + X
					final long x = Long.parseLong(split[4]);
					runner = in -> in + x;
					reverseRunner = out -> out - x;
				} else if (split[4].equals("acc")) { // X + acc
					final long x = Long.parseLong(split[2]);
					runner = in -> x + in;
					reverseRunner = out -> out - x;
				} else {
					throw new IllegalArgumentException("Illegal makeup with +: " + line);
				}
			} else if (split[3].equals("-")) {
				if (split[2].equals("acc")) { // acc - X
					final long x = Long.parseLong(split[4]);
					runner = in -> in - x;
					reverseRunner = out -> out + x;
				} else if (split[4].equals("acc")) { // X - acc
					final long x = Long.parseLong(split[2]);
					runner = in -> x - in;
					reverseRunner = out -> x - out;
				} else {
					throw new IllegalArgumentException("Illegal makeup with +: " + line);
				}
			} else {
				throw new IllegalArgumentException("Illegal modifier with: " + line);
			}
			final Instruction instruction = new ExecutiveInstruction(runner, reverseRunner);
			if (split.length == 5) {
				return instruction;
			}
			if (split.length == 9) {
				final long x = Long.parseLong(split[8]);
				if (split[7].equals("<")) {
					return new ConditionalInstruction(x, (l, c) -> l < c, instruction);
				}
				if (split[7].equals(">")) {
					return new ConditionalInstruction(x, (l, c) -> l > c, instruction);
				}
				throw new IllegalArgumentException("Unexpected condition: " + line);
			}
			throw new IllegalArgumentException("Unexpected length " + split.length + ": " + line);
		}).toList();
	}

	private static interface Instruction {
		long run(long in);
		List<Long> runReverse(long out);
	}

	private static record ExecutiveInstruction(Function<Long, Long> runner, Function<Long, Long> reverseRunner) implements Instruction {
		@Override
		public long run(long in) {
			return runner.apply(in);
		}

		@Override
		public List<Long> runReverse(long out) {
			return Arrays.asList(reverseRunner.apply(out));
		}
	}

	private static record ConditionalInstruction(long compare, BiPredicate<Long, Long> check, Instruction subInstruction) implements Instruction {

		@Override
		public long run(final long in) {
			if (check.test(in, compare)) {
				return subInstruction.run(in);
			}
			return in;
		}

		@Override
		public List<Long> runReverse(long out) {
			final List<Long> result = new ArrayList<>();
			if (!check.test(out, compare)) {
				result.add(out);
			}
			List<Long> ins = subInstruction.runReverse(out);
			for (long in : ins) {
				if (check.test(in, compare)) {
					result.add(in);
				}
			}
			return result;
			
		}
	}
}

//acc = acc + 48 if acc < 460
//acc = 1538 - acc
//acc = 2109 - acc if acc > 1055
//acc = acc + 513
//acc = acc + -8 if acc > 1554
//acc = 3937 - acc
//acc = 4773 - acc if acc > 2385
//acc = acc + 1 if acc > 2380
//acc = 4765 - acc if acc < 2382
//acc = acc + -1 if acc < 2384
//acc = 4769 - acc if acc < 2385
//acc = acc + -359

