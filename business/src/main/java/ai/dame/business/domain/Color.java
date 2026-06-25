package ai.dame.business.domain;

/** The two opposing sides in a game of Dame. Each color is controlled by one player. */
public enum Color {

    /** The light pieces; White moves first and starts on the lower rows (5-7). */
    WHITE,

    /** The dark pieces; starts on the upper rows (0-2). */
    BLACK;

    /** Returns the opposing color. */
    public Color opponent() {
        return this == WHITE ? BLACK : WHITE;
    }
}
