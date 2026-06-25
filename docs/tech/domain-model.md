# Domain Model

The domain layer (`ai.dame.business.domain`) is pure Java with no framework dependencies.
All types are immutable.

## Rules variant (German Dame / Deutsches Damespiel)
- 8x8 board, dark squares only (32 playable squares), 12 men per side.
- Men move/capture diagonally forward only; they cannot capture backward.
- The King (Dame) moves/captures **one** diagonal square in any direction (one-square king,
  not a flying king).
- Capture is mandatory; any maximal capture sequence is legal (longest-sequence rule not used).
- A man reaching the opponent's back row is promoted to King.
- White moves first.

## Board coordinate convention
- 0-indexed `(row, column)`. Row 0 = top (Black home rows 0-2); row 7 = bottom (White home
  rows 5-7). A square is playable when `(row + column)` is odd. White men move toward row 0;
  Black men move toward row 7 (movement not implemented in this increment).

## Class diagram
```mermaid
classDiagram
    class Color {
        <<enum>>
        WHITE
        BLACK
        +opponent() Color
    }
    class Rank {
        <<enum>>
        MAN
        KING
    }
    class Piece {
        +Color color
        +Rank rank
        +man(Color) Piece
        +king(Color) Piece
        +isKing() boolean
    }
    class Square {
        +int row
        +int column
        +of(int, int) Square
        +isPlayable() boolean
    }
    class Board {
        +of(Map~Square,Piece~) Board
        +empty() Board
        +initialPosition() Board
        +pieceAt(Square) Optional~Piece~
        +isEmpty(Square) boolean
        +pieceCount(Color) long
    }
    class GameState {
        +Board board
        +Color playerToMove
        +initial() GameState
    }
    Piece --> Color
    Piece --> Rank
    Board --> Square
    Board --> Piece
    GameState --> Board
    GameState --> Color
```

## Not yet implemented
Move generation, mandatory-capture logic, multi-jump, promotion, and win detection are
deferred to later increments.
