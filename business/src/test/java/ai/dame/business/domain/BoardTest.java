package ai.dame.business.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

class BoardTest {

    @Test
    void emptyBoardHasNoPieces() {
        Board board = Board.empty();
        assertTrue(board.isEmpty(Square.of(7, 0)));
        assertEquals(0, board.pieceCount(Color.WHITE));
    }

    @Test
    void pieceAtReturnsPlacedPiece() {
        Board board = Board.of(Map.of(Square.of(7, 0), Piece.man(Color.WHITE)));
        assertEquals(Piece.man(Color.WHITE), board.pieceAt(Square.of(7, 0)).orElseThrow());
        assertFalse(board.isEmpty(Square.of(7, 0)));
        assertTrue(board.pieceAt(Square.of(0, 1)).isEmpty());
    }

    @Test
    void pieceCountCountsByColor() {
        Board board = Board.of(Map.of(
                Square.of(7, 0), Piece.man(Color.WHITE),
                Square.of(7, 2), Piece.man(Color.WHITE),
                Square.of(0, 1), Piece.man(Color.BLACK)));
        assertEquals(2, board.pieceCount(Color.WHITE));
        assertEquals(1, board.pieceCount(Color.BLACK));
    }

    @Test
    void rejectsPieceOnNonPlayableSquare() {
        assertThrows(IllegalArgumentException.class,
                () -> Board.of(Map.of(Square.of(0, 0), Piece.man(Color.WHITE))));
    }

    @Test
    void piecesMapIsUnmodifiable() {
        Board board = Board.empty();
        assertThrows(UnsupportedOperationException.class,
                () -> board.pieces().put(Square.of(7, 0), Piece.man(Color.WHITE)));
    }

    @Test
    void boardIsImmutableToCallerMutation() {
        Map<Square, Piece> map = new HashMap<>();
        map.put(Square.of(7, 0), Piece.man(Color.WHITE));
        Board board = Board.of(map);
        map.clear();
        assertEquals(1, board.pieceCount(Color.WHITE));
    }
}
