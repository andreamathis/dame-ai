package ai.dame.business.domain;

/**
 * A coordinate on the 8x8 board, 0-indexed. Row 0 is the top edge (Black's home rows),
 * row 7 the bottom edge (White's home rows). Only dark squares — where {@code (row + column)}
 * is odd — are playable; pieces may only occupy playable squares.
 */
public record Square(int row, int column) {

    private static final int SIZE = 8;

    /** Validates that the coordinate lies on the board. */
    public Square {
        if (row < 0 || row >= SIZE || column < 0 || column >= SIZE) {
            throw new IllegalArgumentException(
                    "Square out of bounds: (" + row + ", " + column + ")");
        }
    }

    /** Factory mirroring the canonical constructor. */
    public static Square of(int row, int column) {
        return new Square(row, column);
    }

    /** Returns true if this is a dark, playable square. */
    public boolean isPlayable() {
        return (row + column) % 2 == 1;
    }
}
