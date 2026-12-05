package nl.jessebrand.aoc.aoc2026;

import static nl.jessebrand.aoc.Utils.*;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class D05 {

	public static void main(final String[] args) throws IOException {
		solve(new DigitButton(9), new MultiplyButton(9), new DivideButton(2), new ReplaceButton(1, 9), new OctalButton(), new BackspaceButton());
		solve(new MultiplyButton(5), new MultiplyButton(6), new DigitButton(1), new OctalButton(), new ReplaceButton(0, 8), new BackspaceButton(), new DigitButton(7), new DivideButton(3), new ReplaceButton(1, 9));
//		solve("2026/d05ex");
//		solve("2026/d05");
	}

	private static void solve(final Button...buttons) throws IOException {
		List<List<Button>> sets = permutate(Arrays.asList(buttons), 3);
		final Set<Integer> result = new HashSet<>();
		for (final List<Button> set : sets) {
			int out = execute(set, 0);
			result.add(out);
		}
		out("1: %d", result.stream().mapToInt(i -> i).sum());
		List<Integer> doneList = new ArrayList<>();
		Set<Integer> todoList = new HashSet<>();
		todoList.add(0);
		while (!todoList.isEmpty()) {
			final Set<Integer> newTodoList = new HashSet<>();
			for (final int i : todoList) {
				doneList.add(i);
				for (final Button b : buttons) {
					newTodoList.add(b.execute(i));
				}
			}
			newTodoList.removeAll(doneList);
			todoList = newTodoList;
		}
		out("2: %d", doneList.stream().mapToInt(i -> i).sum());
	}

	private static int execute(final List<Button> set, final int start) {
		int i = start;
		for (final Button button : set) {
			i = button.execute(i);
		}
		return i;
	}

	private static <T> List<List<T>> permutate(List<T> input, int depth) {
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

	private static int limit(int newValue, int oldValue) {
		if (newValue > 9999) {
			return oldValue;
		}
		return newValue;
	}

	private static interface Button {
		int execute(final int old);
	}

	private static final record DigitButton(int target) implements Button {
		@Override
		public int execute(final int old) {
			return limit(old * 10 + target, old);
		}
	}

	private static final record MultiplyButton(int target) implements Button {
		@Override
		public int execute(final int old) {
			return limit(old * target, old);
		}
	}

	private static final record DivideButton(int target) implements Button {
		@Override
		public int execute(final int old) {
			return old / target;
		}
	}

	private static final record ReplaceButton(char src, char target) implements Button {

		ReplaceButton(final int src, final int target) {
			this(("" + src).charAt(0), ("" + target).charAt(0));
		}
		@Override
		public int execute(final int old) {
			return Integer.parseInt(("" + old).replace(src, target));
		}
	}

	private static final record OctalButton() implements Button {
		@Override
		public int execute(final int old) {
			return limit(Integer.parseInt(Integer.toOctalString(old)), old);
		}
	}
	
	private static final record BackspaceButton() implements Button {
		@Override
		public int execute(final int old) {
			final String s = "" + old;
			if (s.length() == 1) {
				return 0;
			}
			return Integer.parseInt(s.substring(0, s.length() - 1));
		}
	}
}

// 1: 17893

