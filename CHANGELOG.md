# Changelog

All notable changes to this project are documented here. The format follows
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and this project
adheres to [Semantic Versioning](https://semver.org/).

## [1.1.0] - 2026-12-23

### Added

- Stress bench `--bench` (`--enemies`, `--coins`, `--seconds`, `--no-cull`) that
  prints `[bench] frames/avgFps/avgMs/maxMs/p95Ms/heapMb/drawn/culled`; the
  window stays hidden and vsync is off so the frame cost is visible.
- `Level` can build a stress level (many enemies/coins) and reports
  `drawnSprites` / `culledSprites`; `Level.totalCoins` keeps the HUD counter
  correct at any coin count.
- JFR profiling reports in `docs/perf/` (before/after).

### Changed

- `Level.draw` now culls sprites against the orthographic camera's AABB
  (`Level.visible`): 5999 draws → 121 at 2000 enemies / 4000 coins, median
  frame time 0.495 → 0.285 ms.

## [1.0.0] - 2026-12-18

### Added

- First playable build: run, jump, five coins, a patrolling enemy, HUD
  (health + coin counter), pause, victory and defeat screens.
- LibGDX 1.14.2 + Kotlin project generated with gdx-liftoff (`core` +
  `lwjgl3`).
- Box2D physics with a fixed 1/60 s step, coin sensors and deferred body
  removal inside `ContactListener`.
- Sprite atlas packed with TexturePacker; Scene2D `uiskin` HUD with a
  FreeType-generated Cyrillic font.
- Runnable JAR (`lwjgl3:jar`) and Construo packages (`packageLinuxX64`,
  `packageWinX64`, `packageMacM1`, `packageMacX64`).
