package nl.jessebrand.aoc;

public final class Counter<T> implements Comparable<Counter<T>> {

	private final T key;

	private int count;

	public Counter(final T key) {
		this(key, 1);
	}

	public Counter(final T key, final int count) {
		this.key = key;
		this.count = count;
	}

	public final void plus() {
		count++;
	}

	public final T getKey() {
		return key;
	}

	public final int getCount() {
		return count;
	}

	@Override
	public final int compareTo(final Counter<T> o) {
		return Integer.compare(count, o.getCount());
	}

	@Override
	public final String toString() {
		return String.format("[%s: %d]", key, count);
	}
}
