package ai.dame.business.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class GameStateTest {

    @Test
    void initialStateHasWhiteToMove() {
        assertEquals(Color.WHITE, GameState.initial().playerToMove());
    }

    @Test
    void initialStateUsesStartingPosition() {
        Board board = GameState.initial().board();
        assertEquals(12, board.pieceCount(Color.WHITE));
        assertEquals(12, board.pieceCount(Color.BLACK));
    }
}
