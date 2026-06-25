# Core Domain Model Implementation Plan

**Status: DONE** — all tasks implemented, tested (`./gradlew build` SUCCESSFUL), reviewed per task, and passed a clean final whole-branch review (Ready to merge). Build uses the Gradle 9.6 wrapper + Java 17 toolchain (see build-setup decision below).

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build the immutable backend domain model for German Dame (Deutsches Damespiel) — board, squares, pieces (men + kings), the two colors, the standard starting position, and the initial game state — with no move logic.

**Architecture:** A pure Java domain layer in the `:business` Gradle module with zero framework dependencies. All domain types are immutable (records or final classes with unmodifiable collections). This first increment also bootstraps the Gradle multi-module build (currently the repo has no build files) so the TDD cycle can run.

**Tech Stack:** Java 17 · Gradle (multi-module) · JUnit 5. (Quarkus 3.36 is deferred to later increments that add `:app`/`:rest`; the pure domain module needs no Quarkus.)

> **Build-setup decision (supersedes the 8.10 mandate below):** the Gradle wrapper is pinned to **9.6**, not 8.10. Homebrew made JDK 26 the default `java`, and Gradle 8.10's daemon cannot run on JDK 26. Gradle 9.6 runs on modern JDKs while the Java 17 toolchain still targets Java 17 bytecode — so no machine-specific JDK path needs to be committed. **TODO before adding `:app`:** confirm Quarkus 3.36 supports Gradle 9.x.

## Global Constraints

- Java 17; Gradle multi-module build; English in all code, tests, docs, and identifiers.
- Base package: `ai.dame.business`. Domain types live in `ai.dame.business.domain`.
- The domain layer has **no** framework dependencies (no Quarkus, no Jakarta) — plain Java only.
- All domain types are **immutable**: use `record` where possible; otherwise a `final` class exposing only unmodifiable collections.
- **Board orientation (fixed convention):** coordinates are 0-indexed. Row `0` is the top edge (Black's home rows `0–2`); row `7` is the bottom edge (White's home rows `5–7`). A square is **playable (dark)** exactly when `(row + column)` is **odd**. Pieces may only occupy playable squares. This yields 12 pieces per side. (a1 maps to `(7,0)` → odd → dark, matching a real board.)
- **White moves first.**
- No move generation, capture logic, or promotion logic in this increment — only static structure and the starting position. Movement/promotion direction is documented for later increments but not implemented.
- Tests are **unit tests** only (pure domain, no I/O), in `business/src/test/java`.

---

## File Structure

| File | Responsibility |
| --- | --- |
| `settings.gradle` | Declares root project `dame-ai` and includes the `:business` module. |
| `build.gradle` | Root build: Java 17 toolchain, Maven Central, JUnit Platform for all subprojects. |
| `business/build.gradle` | `:business` module: JUnit 5 test dependencies. |
| `business/src/main/java/ai/dame/business/domain/Color.java` | The two opposing sides (`WHITE`, `BLACK`) and `opponent()`. |
| `business/src/main/java/ai/dame/business/domain/Rank.java` | Piece rank: `MAN` (Stein) or `KING` (Dame). |
| `business/src/main/java/ai/dame/business/domain/Piece.java` | Immutable piece = color + rank, with `man`/`king` factories and `isKing()`. |
| `business/src/main/java/ai/dame/business/domain/Square.java` | Validated 0-indexed board coordinate with `isPlayable()`. |
| `business/src/main/java/ai/dame/business/domain/Board.java` | Immutable piece placement; lookups, counts, and `initialPosition()`. |
| `business/src/main/java/ai/dame/business/domain/GameState.java` | Immutable snapshot: board + player to move, with `initial()`. |
| `docs/glossar.md` | Glossary of domain terms. |
| `docs/tech/domain-model.md` | Technical doc for the domain model + mermaid class diagram. |
| `docs/handbook/the-game.md` | End-user summary of the game and rules variant chosen. |

Test files mirror each domain class under `business/src/test/java/ai/dame/business/domain/`.

---

### Task 1: Project bootstrap + `Color`

**Files:**
- Create: `settings.gradle`, `build.gradle`, `business/build.gradle`
- Create: `business/src/main/java/ai/dame/business/domain/Color.java`
- Test: `business/src/test/java/ai/dame/business/domain/ColorTest.java`

**Interfaces:**
- Consumes: nothing.
- Produces: `enum Color { WHITE, BLACK }` with `Color opponent()`. Used by `Piece`, `Board`, `GameState`.

- [x] **Step 1: Create the Gradle build files**

`settings.gradle`:
```groovy
rootProject.name = 'dame-ai'
include 'business'
```

`build.gradle`:
```groovy
subprojects {
    apply plugin: 'java'

    java {
        toolchain {
            languageVersion = JavaLanguageVersion.of(17)
        }
    }

    repositories {
        mavenCentral()
    }

    tasks.named('test') {
        useJUnitPlatform()
    }
}
```

`business/build.gradle`:
```groovy
dependencies {
    testImplementation platform('org.junit:junit-bom:5.10.2')
    testImplementation 'org.junit.jupiter:junit-jupiter'
}
```

- [x] **Step 2: Generate the Gradle wrapper**

Run: `gradle wrapper --gradle-version 9.6`
Expected: creates `gradlew`, `gradlew.bat`, and `gradle/wrapper/` pinned to Gradle 9.6.
(If `gradle` is not installed, install it first, e.g. `brew install gradle` or via SDKMAN.)
Do NOT commit a `gradle.properties` that hardcodes `org.gradle.java.home` — the Java 17 toolchain handles the compile target portably.

- [x] **Step 3: Write the failing test**

`business/src/test/java/ai/dame/business/domain/ColorTest.java`:
```java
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
```

- [x] **Step 4: Run the test to verify it fails**

Run: `./gradlew :business:test --tests "ai.dame.business.domain.ColorTest"`
Expected: FAIL — compilation error, `Color` does not exist.

- [x] **Step 5: Write the minimal implementation**

`business/src/main/java/ai/dame/business/domain/Color.java`:
```java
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
```

- [x] **Step 6: Run the test to verify it passes**

Run: `./gradlew :business:test --tests "ai.dame.business.domain.ColorTest"`
Expected: PASS — 3 tests pass.

- [x] **Step 7: Commit**

```bash
git add settings.gradle build.gradle business/build.gradle gradlew gradlew.bat gradle/ \
        business/src/main/java/ai/dame/business/domain/Color.java \
        business/src/test/java/ai/dame/business/domain/ColorTest.java
git commit -m "feat(business): bootstrap module and add Color domain enum"
```

---

### Task 2: `Square`

**Files:**
- Create: `business/src/main/java/ai/dame/business/domain/Square.java`
- Test: `business/src/test/java/ai/dame/business/domain/SquareTest.java`

**Interfaces:**
- Consumes: nothing.
- Produces: `record Square(int row, int column)` with `static Square of(int, int)` and `boolean isPlayable()`. Out-of-bounds coordinates throw `IllegalArgumentException`. Used by `Board`.

- [x] **Step 1: Write the failing test**

`business/src/test/java/ai/dame/business/domain/SquareTest.java`:
```java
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
```

- [x] **Step 2: Run the test to verify it fails**

Run: `./gradlew :business:test --tests "ai.dame.business.domain.SquareTest"`
Expected: FAIL — compilation error, `Square` does not exist.

- [x] **Step 3: Write the minimal implementation**

`business/src/main/java/ai/dame/business/domain/Square.java`:
```java
package ai.dame.business.domain;

/**
 * A coordinate on the 8x8 board, 0-indexed. Row 0 is the top edge (Black's home rows),
 * row 7 the bottom edge (White's home rows). Only dark squares — where {@code (row + column)}
 * is odd — are playable; pieces may only occupy playable squares.
 */
public record Square(int row, int column) {

    private static final int SIZE = 8;

    /** Validates that the coordinate lies on the board. */
    public Square {
        if (row < 0 || row >= SIZE || column < 0 || column >= SIZE) {
            throw new IllegalArgumentException(
                    "Square out of bounds: (" + row + ", " + column + ")");
        }
    }

    /** Factory mirroring the canonical constructor. */
    public static Square of(int row, int column) {
        return new Square(row, column);
    }

    /** Returns true if this is a dark, playable square. */
    public boolean isPlayable() {
        return (row + column) % 2 == 1;
    }
}
```

- [x] **Step 4: Run the test to verify it passes**

Run: `./gradlew :business:test --tests "ai.dame.business.domain.SquareTest"`
Expected: PASS — 4 tests pass.

- [x] **Step 5: Commit**

```bash
git add business/src/main/java/ai/dame/business/domain/Square.java \
        business/src/test/java/ai/dame/business/domain/SquareTest.java
git commit -m "feat(business): add Square coordinate with playability and bounds validation"
```

---

### Task 3: `Rank` + `Piece`

**Files:**
- Create: `business/src/main/java/ai/dame/business/domain/Rank.java`
- Create: `business/src/main/java/ai/dame/business/domain/Piece.java`
- Test: `business/src/test/java/ai/dame/business/domain/PieceTest.java`

**Interfaces:**
- Consumes: `Color` (Task 1).
- Produces: `enum Rank { MAN, KING }`; `record Piece(Color color, Rank rank)` with `static Piece man(Color)`, `static Piece king(Color)`, and `boolean isKing()`. Used by `Board`.

- [x] **Step 1: Write the failing test**

`business/src/test/java/ai/dame/business/domain/PieceTest.java`:
```java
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
```

- [x] **Step 2: Run the test to verify it fails**

Run: `./gradlew :business:test --tests "ai.dame.business.domain.PieceTest"`
Expected: FAIL — compilation error, `Rank`/`Piece` do not exist.

- [x] **Step 3: Write the minimal implementation**

`business/src/main/java/ai/dame/business/domain/Rank.java`:
```java
package ai.dame.business.domain;

/** The rank of a piece. */
public enum Rank {

    /** A normal piece (German: Stein) that moves and captures diagonally forward only. */
    MAN,

    /** A promoted piece (German: Dame) that moves and captures one diagonal square in any direction. */
    KING
}
```

`business/src/main/java/ai/dame/business/domain/Piece.java`:
```java
package ai.dame.business.domain;

/** A single playing piece, defined by its color and rank. Immutable. */
public record Piece(Color color, Rank rank) {

    /** Creates a man of the given color. */
    public static Piece man(Color color) {
        return new Piece(color, Rank.MAN);
    }

    /** Creates a king (Dame) of the given color. */
    public static Piece king(Color color) {
        return new Piece(color, Rank.KING);
    }

    /** Returns true if this piece is a king (Dame). */
    public boolean isKing() {
        return rank == Rank.KING;
    }
}
```

- [x] **Step 4: Run the test to verify it passes**

Run: `./gradlew :business:test --tests "ai.dame.business.domain.PieceTest"`
Expected: PASS — 3 tests pass.

- [x] **Step 5: Commit**

```bash
git add business/src/main/java/ai/dame/business/domain/Rank.java \
        business/src/main/java/ai/dame/business/domain/Piece.java \
        business/src/test/java/ai/dame/business/domain/PieceTest.java
git commit -m "feat(business): add Rank and Piece domain types"
```

---

### Task 4: `Board` core (placement, lookups, counts)

**Files:**
- Create: `business/src/main/java/ai/dame/business/domain/Board.java`
- Test: `business/src/test/java/ai/dame/business/domain/BoardTest.java`

**Interfaces:**
- Consumes: `Square` (Task 2), `Piece` + `Color` (Tasks 1, 3).
- Produces: `final class Board` with `static Board of(Map<Square, Piece>)` (rejects pieces on non-playable squares), `static Board empty()`, `Optional<Piece> pieceAt(Square)`, `boolean isEmpty(Square)`, `long pieceCount(Color)`, `Map<Square, Piece> pieces()` (unmodifiable). `initialPosition()` is added in Task 5.

- [x] **Step 1: Write the failing test**

`business/src/test/java/ai/dame/business/domain/BoardTest.java`:
```java
package ai.dame.business.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
}
```

- [x] **Step 2: Run the test to verify it fails**

Run: `./gradlew :business:test --tests "ai.dame.business.domain.BoardTest"`
Expected: FAIL — compilation error, `Board` does not exist.

- [x] **Step 3: Write the minimal implementation**

`business/src/main/java/ai/dame/business/domain/Board.java`:
```java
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
```

- [x] **Step 4: Run the test to verify it passes**

Run: `./gradlew :business:test --tests "ai.dame.business.domain.BoardTest"`
Expected: PASS — 5 tests pass.

- [x] **Step 5: Commit**

```bash
git add business/src/main/java/ai/dame/business/domain/Board.java \
        business/src/test/java/ai/dame/business/domain/BoardTest.java
git commit -m "feat(business): add immutable Board with placement validation and lookups"
```

---

### Task 5: `Board.initialPosition()`

**Files:**
- Modify: `business/src/main/java/ai/dame/business/domain/Board.java`
- Test: `business/src/test/java/ai/dame/business/domain/BoardInitialPositionTest.java`

**Interfaces:**
- Consumes: everything from Task 4.
- Produces: `static Board initialPosition()` — 12 `MAN` per side: Black on playable squares of rows 0–2, White on rows 5–7; rows 3–4 empty. Used by `GameState.initial()`.

- [x] **Step 1: Write the failing test**

`business/src/test/java/ai/dame/business/domain/BoardInitialPositionTest.java`:
```java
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
}
```

- [x] **Step 2: Run the test to verify it fails**

Run: `./gradlew :business:test --tests "ai.dame.business.domain.BoardInitialPositionTest"`
Expected: FAIL — compilation error, `Board.initialPosition` does not exist.

- [x] **Step 3: Write the minimal implementation**

Add this method to `Board` (and add `import ai.dame...` is unnecessary — same package). Insert after `empty()`:
```java
    /**
     * Builds the standard German Dame starting position: 12 men per side on the dark squares
     * of rows 0-2 (Black) and rows 5-7 (White). Rows 3-4 are empty.
     */
    public static Board initialPosition() {
        Map<Square, Piece> placement = new HashMap<>();
        for (int row = 0; row < 8; row++) {
            for (int column = 0; column < 8; column++) {
                Square square = Square.of(row, column);
                if (!square.isPlayable()) {
                    continue;
                }
                if (row <= 2) {
                    placement.put(square, Piece.man(Color.BLACK));
                } else if (row >= 5) {
                    placement.put(square, Piece.man(Color.WHITE));
                }
            }
        }
        return Board.of(placement);
    }
```

- [x] **Step 4: Run the test to verify it passes**

Run: `./gradlew :business:test --tests "ai.dame.business.domain.BoardInitialPositionTest"`
Expected: PASS — 5 tests pass.

- [x] **Step 5: Commit**

```bash
git add business/src/main/java/ai/dame/business/domain/Board.java \
        business/src/test/java/ai/dame/business/domain/BoardInitialPositionTest.java
git commit -m "feat(business): add standard German Dame starting position"
```

---

### Task 6: `GameState`

**Files:**
- Create: `business/src/main/java/ai/dame/business/domain/GameState.java`
- Test: `business/src/test/java/ai/dame/business/domain/GameStateTest.java`

**Interfaces:**
- Consumes: `Board` (Tasks 4–5), `Color` (Task 1).
- Produces: `record GameState(Board board, Color playerToMove)` with `static GameState initial()` returning the initial position with `WHITE` to move.

- [x] **Step 1: Write the failing test**

`business/src/test/java/ai/dame/business/domain/GameStateTest.java`:
```java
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
```

- [x] **Step 2: Run the test to verify it fails**

Run: `./gradlew :business:test --tests "ai.dame.business.domain.GameStateTest"`
Expected: FAIL — compilation error, `GameState` does not exist.

- [x] **Step 3: Write the minimal implementation**

`business/src/main/java/ai/dame/business/domain/GameState.java`:
```java
package ai.dame.business.domain;

/** An immutable snapshot of a game in progress: the board and whose turn it is. */
public record GameState(Board board, Color playerToMove) {

    /** Returns the starting state of a new game: the initial position with White to move. */
    public static GameState initial() {
        return new GameState(Board.initialPosition(), Color.WHITE);
    }
}
```

- [x] **Step 4: Run the full test suite to verify everything passes**

Run: `./gradlew :business:test`
Expected: PASS — all tests across all test classes pass.

- [x] **Step 5: Commit**

```bash
git add business/src/main/java/ai/dame/business/domain/GameState.java \
        business/src/test/java/ai/dame/business/domain/GameStateTest.java
git commit -m "feat(business): add GameState with initial game snapshot"
```

---

### Task 7: Documentation (glossary, tech doc, handbook)

**Files:**
- Create: `docs/glossar.md`
- Create: `docs/tech/domain-model.md`
- Create: `docs/handbook/the-game.md`

**Interfaces:**
- Consumes: all domain types. Produces: documentation only (no code).

- [x] **Step 1: Write the glossary**

`docs/glossar.md`:
```markdown
# Glossary

| Term | German | Meaning / Code type |
| --- | --- | --- |
| Dame | Dame | The game (German Draughts / Deutsches Damespiel); also the German word for a King. |
| Man | Stein | A normal piece. Moves/captures diagonally forward only. `Rank.MAN`. |
| King | Dame | A promoted piece. Moves/captures one diagonal square in any direction. `Rank.KING`. |
| Color | Farbe | A side: `WHITE` or `BLACK`. Each color is controlled by one player. `Color`. |
| Square | Feld | A 0-indexed board coordinate. Only dark (playable) squares hold pieces. `Square`. |
| Playable square | Spielfeld | A dark square where `(row + column)` is odd. |
| Board | Brett | The immutable placement of all pieces. `Board`. |
| Game state | Spielstand | Board plus the player to move. `GameState`. |
| Mandatory capture | Schlagzwang | A capture must be taken when available (rule; not yet implemented). |
```

- [x] **Step 2: Write the technical doc with a class diagram**

`docs/tech/domain-model.md`:
```markdown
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
\`\`\`mermaid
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
        +of(Map) Board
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
\`\`\`

## Not yet implemented
Move generation, mandatory-capture logic, multi-jump, promotion, and win detection are
deferred to later increments.
```

- [x] **Step 3: Write the handbook entry**

`docs/handbook/the-game.md`:
```markdown
# The Game

dame-ai is German Draughts (Deutsches Damespiel) for two online players.

## Rules at a glance
- Played on the dark squares of an 8x8 board; each player starts with 12 men.
- Men move one square diagonally forward and capture forward only.
- Reaching the far side promotes a man to a Dame (King), which moves and captures one
  square diagonally in any direction.
- If you can capture, you must. Keep capturing while captures remain.
- White moves first. You win when your opponent has no legal move left.
```

- [x] **Step 4: Commit**

```bash
git add docs/glossar.md docs/tech/domain-model.md docs/handbook/the-game.md
git commit -m "docs: document domain model, glossary, and game rules"
```

---

### Task 8: Finalize the iteration

- [x] **Step 1: Run the full build and test suite**

Run: `./gradlew build`
Expected: BUILD SUCCESSFUL; all `:business` tests pass.

- [x] **Step 2: Mark this plan finished**

Add a line at the top of this file under the title: `**Status: DONE**`, and verify every checkbox above is checked.

- [x] **Step 3: Request review**

Per CLAUDE.md Definition of Done, request a review (superpowers:requesting-code-review) covering: no cyclic dependencies, glossary-aligned class names, correct packages, class size, clean-architecture adherence, test coverage, and that docs are updated.

---

## Self-Review

**1. Spec coverage** — every chosen requirement maps to a task:
- 8x8 board, dark squares only, coordinate convention → `Square` (Task 2), Global Constraints.
- Two colors / players → `Color` (Task 1).
- Men + kings → `Rank` + `Piece` (Task 3).
- 12 pieces per side, starting position, empty middle rows → `Board.initialPosition()` (Task 5).
- Immutable game state, White to move first → `GameState` (Task 6).
- Build can run TDD → Gradle bootstrap (Task 1).
- Docs (glossary, tech, handbook) per DoD → Task 7. Review per DoD → Task 8.
- Explicitly out of scope (documented, not built): move generation, capture, promotion, win detection.

**2. Placeholder scan** — no TBD/TODO/"add error handling"/"similar to" placeholders; every code and test step contains complete code and exact commands with expected output.

**3. Type consistency** — names are stable across tasks: `Color.opponent()`, `Square.of`/`isPlayable`, `Piece.man`/`king`/`isKing`, `Board.of`/`empty`/`initialPosition`/`pieceAt`/`isEmpty`/`pieceCount`/`pieces`, `GameState.initial`/`board`/`playerToMove`. `Board.initialPosition()` is declared as produced in Task 5 and consumed in Task 6. `pieceCount` returns `long` (Stream.count) and tests compare against int literals — fine via JUnit's `assertEquals(long, long)` widening.

No gaps found.