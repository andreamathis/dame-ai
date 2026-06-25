# Glossary

| Term | German | Meaning / Code type |
| --- | --- | --- |
| Dame | Dame | The game (German Draughts / Deutsches Damespiel); also the German word for a King. |
| Man | Stein | A normal piece. Moves/captures diagonally forward only. `Rank.MAN`. |
| King | Dame | A promoted piece. Moves/captures one diagonal square in any direction. `Rank.KING`. |
| Rank | Rang | The rank of a piece: MAN (Stein) or KING (Dame). Enum Rank. |
| Color | Farbe | A side: `WHITE` or `BLACK`. Each color is controlled by one player. `Color`. |
| Square | Feld | A 0-indexed board coordinate. Only dark (playable) squares hold pieces. `Square`. |
| Playable square | Spielfeld | A dark square where `(row + column)` is odd. |
| Board | Brett | The immutable placement of all pieces. `Board`. |
| Game state | Spielstand | Board plus the player to move. `GameState`. |
| Mandatory capture | Schlagzwang | A capture must be taken when available (rule; not yet implemented). |
