# Puddle Bloom — Artisanal Koi & Botanical Sanctuary Edition

A handcrafted **Japanese watercolor & glazed-porcelain colour-flood puzzle game** for Android built with Kotlin & Jetpack Compose.

## Download

Grab the signed, Play Store-ready Android APK (`puddle-bloom-v2.0.0.apk`, Android 8.0+ / API 26+) directly from [GitHub Releases](https://github.com/neupaneSushant/puddle-bloom/releases).

## Artisanal Craft & Visual Direction (v2.0.0)

- **Interactive Koi & Lotus Sanctuary Home Screen:** Opens into a living courtyard pond where 3 watercolor Koi fish glide beneath swaying lily pads and blooming lotuses. Touching anywhere on the water spawns concentric ripples and acoustic water-marimba chimes.
- **6 Handcrafted Botanical Biomes:** Each difficulty chapter has its own distinct watercolor atmosphere, Komorebi sunbeams, swaying bamboo/fern foliage, and carved Hinoki/stone Kintsugi basin (*Morning Moss Courtyard*, *Misty Bamboo Stream*, *Sunlit Hinoki Veranda*, *Paper Lantern Dusk*, *Sakura Rain Terrace*, and *Starlit Kintsugi Basin*).
- **Seamless Connected Liquid Pond & Unfurling Flowers:**
  - Corner-aware contour union merges connected bloomed cells into one continuous shimmering pond with rounded outer shores, tangent Kintsugi water meniscus, animated water caustics, and swimming Koi silhouettes.
  - Arcing raindrop projectiles splash into the frontier and trigger hop-by-hop waves where 3D carved ceramic stones submerge and unfurl petal-by-petal into **5 distinct botanical species** (*Water Lotus*, *Calendula Marigold*, *Ginkgo Clover*, *Notched Sakura*, *Night Iris*)—preserving each tile's original colour and colour-blind emblem.
- **Physical 3D Glazed Porcelain Controls & Live Touch Preview:**
  - Sculpted ceramic stones physically depress downward with spring rebound and reveal a live frontier levitation + `+N` capture preview when held.
  - Custom crystal teardrop vessel & curved bamboo stem holding glistening hanging dewdrops for remaining moves.
- **Winding Koi-Stream Saga Map:** Full-screen sinusoidal flowing river map winding across all 6 biomes with lotus-crowned 3-star stepping stones.
- **Editorial Typography:** Bundled OFL **DM Serif Display** + **Poppins** typography (zero generic Material buttons or progress bars).
- **Acoustic Rosewood Marimba & Courtyard Rain Soundscape:** Real-time synthesized rosewood marimba + Minnaert water-bubble chirp notes + toggleable Paul-Kellet pink-noise rain-on-bamboo soundscape.
- **High-Res Botanical Postcard Sharing:** Renders a `1080×1350` PNG Botanical Postcard of your actual bloomed pond via `FileProvider` alongside the emoji-grid share summary.
- **Zen Sanctuary Edition (Ad-Free Mode):** Built-in ad-free Play Store premium toggle in the Sanctuary Journal alongside lifetime stats and High-Contrast Accessibility emblems.

## Core Puzzle Mechanics

- **Orthogonal Flood Only:** Territory begins at `(0, 0)` plus orthogonally connected matching tiles (`6×6` up to `10×10`). Diagonals never connect.
- **Colour-Blind First:** Every colour carries a permanent bespoke emblem (**Droplet, Sun, Leaf, Star, Moon**) on dry stones, flower hearts, and porcelain buttons.
- **Fair Dewdrops:** Productive taps cost `1` dewdrop; zero-capture taps cost `0` dewdrops.
- **Exact Solver & Seeded Blob Generator:** Monochromatic component-graph exact solver (`BFS` for `6×6–7×7`, `IDA*` with admissible eccentricity + colour heuristic and forced-colour dominance pruning for `8×8–10×10`) verifies every organic blob board (`start ≤ 20%`, best first move `15%–60%`, `par ∈ [4, 14]`) and powers live mid-game **Compass Hints**.
- **Worldwide Daily Sanctuary:** Date-seeded `8×8` board with zero server required, consecutive-days-played streak, and PNG Postcard + emoji-grid sharing.

## Building in Android Studio

```bash
git clone https://github.com/neupaneSushant/puddle-bloom.git
cd puddle-bloom
./gradlew testDebugUnitTest assembleDebug
```
