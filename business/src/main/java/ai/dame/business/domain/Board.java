package ai.dame.business.domain;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * An immutable snapshot of all pieces on the board, keyed by the square they occupy.
 * Empty squares are absent from the map; all occupied squares must be playable.
 */
public final class Board {

    private final Map<Square, Piece> pieces;

    private Board(Map<Square, Piece> pieces) {
        this.pieces = Collections.unmodifiableMap(new HashMap<>(pieces));
    }

    /** Creates a board from the given placement. Rejects pieces on non-playable squares. */
    public static Board of(Map<Square, Piece> placement) {
        for (Square square : placement.keySet()) {
            if (!square.isPlayable()) {
                throw new IllegalArgumentException("Piece on non-playable square: " + square);
            }
        }
        return new Board(placement);
    }

    /** Returns an empty board with no pieces. */
    public static Board empty() {
        return new Board(Map.of());
    }

    /** Returns the piece on the given square, or empty if it is unoccupied. */
    public Optional<Piece> pieceAt(Square square) {
        return Optional.ofNullable(pieces.get(square));
    }

    /** Returns true if the given square has no piece on it. */
    public boolean isEmpty(Square square) {
        return !pieces.containsKey(square);
    }

    /** Counts the pieces of the given color currently on the board. */
    public long pieceCount(Color color) {
        return pieces.values().stream().filter(piece -> piece.color() == color).count();
    }

    /** Returns the immutable placement map. */
    public Map<Square, Piece> pieces() {
        return pieces;
    }
}
