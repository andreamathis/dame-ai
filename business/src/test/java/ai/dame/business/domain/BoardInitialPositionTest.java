package ai.dame.business.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class BoardInitialPositionTest {

    @Test
    void eachSideHasTwelveMen() {
        Board board = Board.initialPosition();
        assertEquals(12, board.pieceCount(Color.WHITE));
        assertEquals(12, board.pieceCount(Color.BLACK));
    }

    @Test
    void blackOccupiesTopThreeRows() {
        Board board = Board.initialPosition();
        assertEquals(Piece.man(Color.BLACK), board.pieceAt(Square.of(0, 1)).orElseThrow());
        assertEquals(Piece.man(Color.BLACK), board.pieceAt(Square.of(2, 7)).orElseThrow());
    }

    @Test
    void whiteOccupiesBottomThreeRows() {
        Board board = Board.initialPosition();
        assertEquals(Piece.man(Color.WHITE), board.pieceAt(Square.of(7, 0)).orElseThrow());
        assertEquals(Piece.man(Color.WHITE), board.pieceAt(Square.of(5, 6)).orElseThrow());
    }

    @Test
    void middleRowsAreEmpty() {
        Board board = Board.initialPosition();
        assertTrue(board.isEmpty(Square.of(3, 2)));
        assertTrue(board.isEmpty(Square.of(4, 5)));
    }

    @Test
    void startingPositionHasNoKings() {
        Board board = Board.initialPosition();
        board.pieces().values().forEach(piece -> assertEquals(Rank.MAN, piece.rank()));
    }

    @Test
    void everyPlayableSquareMatchesTheStandardLayout() {
        Board board = Board.initialPosition();
        for (int row = 0; row < 8; row++) {
            for (int column = 0; column < 8; column++) {
                Square square = Square.of(row, column);
                if (square.isPlayable() && row <= 2) {
                    assertEquals(Piece.man(Color.BLACK), board.pieceAt(square).orElseThrow(),
                            "expected Black man at " + square);
                } else if (square.isPlayable() && row >= 5) {
                    assertEquals(Piece.man(Color.WHITE), board.pieceAt(square).orElseThrow(),
                            "expected White man at " + square);
                } else {
                    assertTrue(board.isEmpty(square), "expected empty at " + square);
                }
            }
        }
    }
}
