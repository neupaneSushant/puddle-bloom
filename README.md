# Puddle Bloom

A cozy, tactile **rain-garden colour-flood puzzle game** for Android built with Kotlin & Jetpack Compose.

> **Art Direction — Botanical Dewdrop Glass:** Misty twilight rain showers gradually break into a warm golden-hour sunbreak as your puddle blooms from 0% to 100%. Dormant rain-pebble tiles transform into glossy, luminous jewel glass ringed by a glowing shoreline perimeter, accompanied by cascading pentatonic water-drop chimes and tactile haptic ripples.

## Download

Grab the latest installable Android APK directly from the [GitHub Releases](https://github.com/neupaneSushant/puddle-bloom/releases) page (Android 8.0+ / API 26+).

## Core Mechanics

- **Square Grid & Colour-Blind Accessibility:** Starts at `6×6` (4 colours) and ramps up to `7×7`, `8×8`, `9×9`, and `10×10` (5 colours). Every colour carries a bespoke vector symbol (**Droplet, Sun, Leaf, Star, Moon**) permanently visible on both tiles and palette buttons.
- **Orthogonal Flood Only:** Territory begins at the top-left tile `(0, 0)` and automatically includes orthogonally connected matching tiles. Diagonals never connect.
- **One-Tap Control Scheme:** Tap a colour pebble to bloom every matching unowned tile touching your region in a single outward wave. Owned tiles keep their original colour — only their state shifts from dormant pebble to luminous bloomed glass.
- **Fair Drop Accounting:** Every productive tap costs `1` raindrop. Tapping a colour that captures nothing costs `0` drops (never punishes a useless tap).
- **Exact Solver & Par Stars:**
  - Every generated board is verified by an exact monochromatic component-graph solver (`BFS` for small boards, `IDA*` with admissible graph-eccentricity + remaining-colour heuristic and dominance pruning for `8×8–10×10`).
  - `≤ par` drops = **3 stars (Perfect!)**, `par + 1` = **2 stars**, any other win = **1 star**.
- **Undo, Hint, Restart & Rescue:**
  - **Undo:** `1` free per level (restores territory and refunds the drop); extra undos via rewarded boost.
  - **Restart:** Free and unlimited — no lives, no energy, ever.
  - **Hint:** Powered by the live exact solver from any mid-game state (`1` free per day, then rewarded boost).
  - **Fail Rescue:** Running out of drops offers `+3 Drops` via rewarded boost alongside a free Retry.
- **Seeded Blob Level Generator:** Generates lush colour blobs (never random noise), eliminates isolated single-tile islands, and filters out unfair boards (`start ≤ 20%`, best first move `15%–60%`, `par ∈ [4, 14]`).
- **Worldwide Daily Challenge:** Seeded deterministically from `YYYY-MM-DD` with zero server required, tracks consecutive days **played** streak, and shares results with `% bloomed`, drops vs par, and an emoji grid of the final board.

## Difficulty Ramp

| Levels | Board | Colours | Slack over Par | Tier |
| :--- | :---: | :---: | :---: | :--- |
| 1–5 | 6×6 | 4 | +4 | Dewdrop Meadow |
| 6–15 | 7×7 | 4 | +3 | Fern Creek |
| 16–30 | 8×8 | 5 | +3 | Lotus Pond |
| 31–60 | 8×8 | 5 | +2 | Twilight Shower |
| 61–100 | 9×9 | 5 | +2 | Monsoon Garden |
| 101+ | 9×9–10×10 | 5 | +1 | Tempest Bloom |

## Opening in Android Studio

1. Clone the repository:
   ```bash
   git clone https://github.com/neupaneSushant/puddle-bloom.git
   ```
2. Open the folder in **Android Studio** (Ladybug / Koala or newer, JDK 17+, Android SDK 35).
3. Run the `app` configuration on an emulator or physical Android device, or run unit tests via:
   ```bash
   ./gradlew testDebugUnitTest
   ```

## Project Structure

```text
app/src/main/java/com/puddlebloom/game/
├── MainActivity.kt
├── engine/
│   ├── TileColor.kt          # 5 colours, accessibility symbols & share emojis
│   ├── SeededRandom.kt       # Deterministic SplitMix64 PRNG & FNV-1a string seeds
│   ├── DifficultyConfig.kt   # Exact 6-tier difficulty curve + Daily config
│   ├── Board.kt              # Orthogonal flood fill, wave distances & isolated-tile fixer
│   ├── FloodSolver.kt        # Exact component-graph BFS & IDA* solver (par + live hints)
│   ├── LevelGenerator.kt     # Seeded blob generator with quality gates & solver check
│   ├── GameSession.kt        # Immutable game state machine & star rating rules
│   └── DailyChallenge.kt     # Date-seeded daily challenge, play streak & emoji share grid
├── data/
│   └── ProgressRepository.kt # Jetpack DataStore local persistence
├── audio/
│   └── BloomSoundEngine.kt   # Real-time synthesized pentatonic water-drop AudioTrack chimes
├── ads/
│   └── RewardedAdController.kt # AdMob-ready rewarded boost placements
└── ui/
    ├── GameViewModel.kt
    ├── PuddleBloomScreen.kt
    ├── theme/PuddleTheme.kt
    └── components/
        ├── RainGardenBackground.kt
        ├── PuddleBoardCanvas.kt
        ├── TileSymbols.kt
        ├── TopHud.kt
        ├── PaletteDock.kt
        └── Overlays.kt
```
