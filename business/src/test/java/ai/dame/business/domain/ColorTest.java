package ai.dame.business.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class ColorTest {

    @Test
    void opponentOfWhiteIsBlack() {
        assertEquals(Color.BLACK, Color.WHITE.opponent());
    }

    @Test
    void opponentOfBlackIsWhite() {
        assertEquals(Color.WHITE, Color.BLACK.opponent());
    }

    @Test
    void hasExactlyTwoColors() {
        assertEquals(2, Color.values().length);
    }
}
