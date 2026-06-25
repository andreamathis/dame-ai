package ai.dame.business.domain;

/** A single playing piece, defined by its color and rank. Immutable. */
public record Piece(Color color, Rank rank) {

    /** Creates a man of the given color. */
    public static Piece man(Color color) {
        return new Piece(color, Rank.MAN);
    }

    /** Creates a king (Dame) of the given color. */
    public static Piece king(Color color) {
        return new Piece(color, Rank.KING);
    }

    /** Returns true if this piece is a king (Dame). */
    public boolean isKing() {
        return rank == Rank.KING;
    }
}
