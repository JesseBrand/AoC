package nl.jessebrand.aoc.aoc2026;

import static java.lang.Integer.parseInt;
import static java.lang.Integer.toOctalString;
import static nl.jessebrand.aoc.Utils.out;
import static nl.jessebrand.aoc.Utils.permutate;
import static nl.jessebrand.aoc.Utils.readFileSS;

import java.io.IOException;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class D05 {

	public static void main(final String[] args) throws IOException {
//		solve(new DigitButton(9), new MultiplyButton(9), new DivideButton(2), new ReplaceButton(1, 9), new OctalButton(), new BackspaceButton());
//		solve(new MultiplyButton(5), new MultiplyButton(6), new DigitButton(1), new OctalButton(), new ReplaceButton(0, 8), new BackspaceButton(), new DigitButton(7), new DivideButton(3), new ReplaceButton(1, 9));
		solve("2026/d05ex");
		solve("2026/d05");
	}

	private static void solve(final String file) throws IOException {
		solve(readFileSS(file).stream().map(D05::parse).toList());
	}

	private static Button parse(final String string) {
		final String elem = string.substring(1, string.length() - 1);
		if (elem.equals("oct")) {
			return new OctalButton();
		}
		if (elem.equals("bksp")) {
			return new BackspaceButton();
		}
		if (elem.length() == 1) {
			return new DigitButton(parseInt(elem));
		}
		if (elem.charAt(0) == '*') {
			return new MultiplyButton(parseInt(elem.substring(1, 2)));
		}
		if (elem.charAt(0) == '/') {
			return new DivideButton(parseInt(elem.substring(1, 2)));
		}
		if (elem.length() == 4) {
			return new ReplaceButton(parseInt(elem.substring(0, 1)), parseInt(elem.substring(3, 4)));
		}
		throw new IllegalArgumentException(elem);
	}

//	private static void solve(final Button...buttonArr) throws IOException {
//		solve(Arrays.asList(buttonArr));
//	}

	private static void solve(final Collection<Button> buttons) throws IOException {
		final List<List<Button>> sets = permutate(buttons, 3);
		out("1: %d", sets.stream().mapToInt(D05::execute).distinct().sum());

		final Set<Integer> checkedList = new HashSet<>();
		Set<Integer> todoList = new HashSet<>();
		todoList.add(0);
		while (!todoList.isEmpty()) {
			final Set<Integer> newTodoList = new HashSet<>();
			for (final int i : todoList) {
				for (final Button b : buttons) {
					newTodoList.add(b.execute(i));
				}
			}
			checkedList.addAll(todoList);
			newTodoList.removeAll(checkedList);
			todoList = newTodoList;
		}
		out("2: %d", checkedList.stream().mapToInt(i -> i).sum());
	}

	private static int execute(final List<Button> set) {
		int i = 0;
		for (final Button button : set) {
			i = button.execute(i);
		}
		return i;
	}

	private static int limit(final int newValue, final int oldValue) {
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
		@Override
		public String toString() {
			return String.format("[%s]", target);
		}
	}

	private static final record MultiplyButton(int target) implements Button {
		@Override
		public int execute(final int old) {
			return limit(old * target, old);
		}
		@Override
		public String toString() {
			return String.format("[*%s]", target);
		}
	}

	private static final record DivideButton(int target) implements Button {
		@Override
		public int execute(final int old) {
			return old / target;
		}
		@Override
		public String toString() {
			return String.format("[/%s]", target);
		}
	}

	private static final record ReplaceButton(char src, char target) implements Button {

		ReplaceButton(final int src, final int target) {
			this(("" + src).charAt(0), ("" + target).charAt(0));
		}
		@Override
		public int execute(final int old) {
			return parseInt(("" + old).replace(src, target));
		}
		@Override
		public String toString() {
			return String.format("[%c->%c]", src, target);
		}
	}

	private static final record OctalButton() implements Button {
		@Override
		public int execute(final int old) {
			return limit(parseInt(toOctalString(old)), old);
		}
		@Override
		public String toString() {
			return "[oct]";
		}
	}
	
	private static final record BackspaceButton() implements Button {
		@Override
		public int execute(final int old) {
			final String s = "" + old;
			if (s.length() == 1) {
				return 0;
			}
			return parseInt(s.substring(0, s.length() - 1));
		}
		@Override
		public String toString() {
			return "[bksp]";
		}
	}
}

// 1: 17893
// 2: 45651060
