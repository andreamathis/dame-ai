package ai.dame.business.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class PieceTest {

    @Test
    void manFactoryCreatesManOfColor() {
        Piece piece = Piece.man(Color.WHITE);
        assertEquals(Color.WHITE, piece.color());
        assertEquals(Rank.MAN, piece.rank());
        assertFalse(piece.isKing());
    }

    @Test
    void kingFactoryCreatesKingOfColor() {
        Piece piece = Piece.king(Color.BLACK);
        assertEquals(Color.BLACK, piece.color());
        assertEquals(Rank.KING, piece.rank());
        assertTrue(piece.isKing());
    }

    @Test
    void piecesWithSameColorAndRankAreEqual() {
        assertEquals(Piece.man(Color.WHITE), Piece.man(Color.WHITE));
    }
}
