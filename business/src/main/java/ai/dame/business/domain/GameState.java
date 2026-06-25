package ai.dame.business.domain;

/** An immutable snapshot of a game in progress: the board and whose turn it is. */
public record GameState(Board board, Color playerToMove) {

    /** Returns the starting state of a new game: the initial position with White to move. */
    public static GameState initial() {
        return new GameState(Board.initialPosition(), Color.WHITE);
    }
}
