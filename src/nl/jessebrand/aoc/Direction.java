package nl.jessebrand.aoc;

public enum Direction {
	NORTH(0, -1),
	EAST(1, 0),
	SOUTH(0, 1),
	WEST(-1, 0);
	
	private final int xInc;
	private final int yInc;

	private Direction(final int xInc, final int yInc) {
		this.xInc = xInc;
		this.yInc = yInc;
	}
	
	public int getXInc() {
		return xInc;
	}
	
	public int getYInc() {
		return yInc;
	}

	public Direction reverse() {
		return switch(this) {
		case NORTH -> Direction.SOUTH;
		case EAST -> Direction.WEST;
		case SOUTH -> Direction.NORTH;
		case WEST -> Direction.EAST;
		};
	}

	public Direction rotateLeft() {
		return switch(this) {
			case NORTH -> Direction.WEST;
			case EAST -> Direction.NORTH;
			case SOUTH -> Direction.EAST;
			case WEST -> Direction.SOUTH;
		};
	}

	public Direction rotateRight() {
		return switch(this) {
		case NORTH -> Direction.EAST;
		case EAST -> Direction.SOUTH;
		case SOUTH -> Direction.WEST;
		case WEST -> Direction.NORTH;
		};
	}

	public Point apply(Point p) {
		return switch(this) {
		case NORTH -> new Point(p.x(), p.y() - 1);
		case EAST -> new Point(p.x() + 1, p.y());
		case SOUTH -> new Point(p.x(), p.y() + 1);
		case WEST -> new Point(p.x() - 1, p.y());
		};
	}
}
