# CoinQuest

2D platformer prototype built with LibGDX 1.14 + Kotlin (college practical
training, day 5).

**Version: 1.1.0** · LibGDX 1.14.2 · Kotlin 2.5 · JVM (JDK 17+)

## Питч

**Питч (30 сек):** «CoinQuest — 2D-платформер на LibGDX 1.14 + Kotlin: соберите пять
монет, не попавшись патрульному врагу. Уникальность: фиксированный шаг Box2D, все
спрайты в одном атласе TexturePacker, HUD на Scene2D и готовые пакеты со своей JVM
на Linux / Windows / Mac. Статус: JAR 1.1.0.»

**Core loop:** «бегай и прыгай по платформам → собирай монеты → избегай врага
(3 попадания — проигрыш) → собери все пять и победи».

**USP:** атлас + Box2D с фиксированным шагом + Construo-пакеты со встроенной JVM.

## Controls

| Action | Keys |
| --- | --- |
| Move | `A` / `D` or `←` / `→` |
| Jump | `Space` |
| Pause | `Esc` or the **Пауза** button |

Collect all five coins without touching the patrol enemy. Three hits end the
run; collecting every coin wins it.

## Requirements

- JDK **17+** to build and run from source (the Construo packages bundle their own JVM).
- Git LFS: assets are tracked through LFS (`.gitattributes`); run `git lfs pull`
  after cloning, otherwise textures and fonts come back as pointer stubs.

## Run

```sh
./gradlew lwjgl3:run
```

Runnable JAR:

```sh
./gradlew lwjgl3:jar
java -jar lwjgl3/build/libs/CoinQuest-1.0.0.jar
```

Construo packages with a bundled JVM (no Java needed on the target machine):

```sh
./gradlew lwjgl3:packageLinuxX64   # or packageWinX64 / packageMacM1 / packageMacX64
```

## Structure

- `core/` — game logic: `Constants`, `GameState`, `Assets`, `Player`, `Enemy`,
  `Level`, `Hud`, `CoinQuest`.
- `lwjgl3/` — desktop launcher and Construo targets.
- `assets/` — `images/game.atlas` (TexturePacker), `ui/` (Scene2D skin),
  `fonts/` (TTF for FreeType), `raw/` (sprite sources).

## Techniques

- Fixed-timestep Box2D (1/60 s) with an accumulator; coin fixtures are sensors.
- `ContactListener` defers body removal until after the physics step.
- Ground detection from the contact point, so side touches do not count as
  footing.
- `AssetManager` + one TexturePacker atlas for every sprite.
- Scene2D `Stage`/`Table` HUD; Cyrillic font generated at runtime with
  gdx-freetype.
- `InputMultiplexer` (Stage first, game input second) and a
  `sealed interface GameState` for Playing / Won / Lost.

## Stress bench and profiling (day 8, lab 4)

`--bench` runs a load scenario without a window (vsync off, unlimited FPS) and
prints `[bench] …` metrics; `--enemies N` / `--coins N` / `--seconds S` tune it.
`--no-cull` disables frustum culling for the before/after comparison.

```sh
java -jar lwjgl3/build/libs/CoinQuest-1.0.0.jar --bench --enemies 20 --coins 50
java -jar lwjgl3/build/libs/CoinQuest-1.0.0.jar --bench --enemies 2000 --coins 4000
java -jar lwjgl3/build/libs/CoinQuest-1.0.0.jar --bench --enemies 2000 --coins 4000 --no-cull
```

### Profile (JFR, 2000 enemies / 4000 coins, 5 s)

Recorded with `-XX:StartFlightRecording=filename=bench.jfr,settings=profile`
(plus `jdk.ExecutionSample` at 1 ms). Reports: `docs/perf/jfr-before.txt`,
`docs/perf/jfr-after.txt`.

| | before | after |
| --- | --- | --- |
| samples in `Level.draw` | 117 / 143 (82 %) | 0 |
| leaf frames | `Sprite.draw` 95, `Sprite.getVertices` 16 | `Body.getPosition` 3, no draw frames |

### Before / after

Medians of 3 runs, same machine, `--seconds 5`.

| Scenario | drawn / culled | avg ms before | avg ms after | p95 ms before → after |
| --- | --- | --- | --- | --- |
| 20 enemies, 50 coins (task example) | 69 / 0 → 61 / 8 | 0.074 | 0.074 | 0.115 → 0.147 |
| 20 enemies, 2000 coins | 2019 / 0 → 121 / 1898 | 0.130 | 0.073 | 0.198 → 0.147 |
| 2000 enemies, 4000 coins | 5999 / 0 → 121 / 5878 | 0.495 | 0.285 | 0.840 → 0.401 |

**Hypothesis:** `Level.draw` sent every sprite to `SpriteBatch` (82 % of JFR
samples, 6000 draws/frame), while the camera shows only ~20 m of a level where
the stress grid stretches to 360 m — 98 % of the sprites were off-screen.

**Change:** one — an AABB visibility test against the orthographic camera in
`Level.visible()`; sprites outside it are skipped (`Level.draw`).

**Result:** draws drop from 5999 to 121 and the frame time falls by ~42 % at the
heavy load; at the task's own scale (20/50) nothing changes, because there the
frame is 250× under the 60 FPS budget and there is no bottleneck.

## License

Code: MIT — `LICENSE`. Art and assets: CC BY 4.0 — `LICENSE-ART.md`.
Third-party assets are listed in `CREDITS.md`.
