package ai.dame.business.domain;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class SquareTest {

    @Test
    void darkSquaresArePlayable() {
        assertTrue(Square.of(7, 0).isPlayable()); // a1, dark
        assertTrue(Square.of(0, 1).isPlayable());
    }

    @Test
    void lightSquaresAreNotPlayable() {
        assertFalse(Square.of(7, 7).isPlayable()); // h1, light
        assertFalse(Square.of(0, 0).isPlayable());
    }

    @Test
    void rejectsRowOutOfBounds() {
        assertThrows(IllegalArgumentException.class, () -> Square.of(-1, 0));
        assertThrows(IllegalArgumentException.class, () -> Square.of(8, 0));
    }

    @Test
    void rejectsColumnOutOfBounds() {
        assertThrows(IllegalArgumentException.class, () -> Square.of(0, -1));
        assertThrows(IllegalArgumentException.class, () -> Square.of(0, 8));
    }
}
