# Changelog

All notable changes to this project are documented here. The format follows
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and this project
adheres to [Semantic Versioning](https://semver.org/).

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
