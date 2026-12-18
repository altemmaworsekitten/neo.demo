# CoinQuest

2D platformer prototype built with LibGDX 1.14 + Kotlin (college practical
training, day 5).

**Version: 1.0.0** · LibGDX 1.14.2 · Kotlin 2.5 · JVM (JDK 17+)

## Controls

| Action | Keys |
| --- | --- |
| Move | `A` / `D` or `←` / `→` |
| Jump | `Space` |
| Pause | `Esc` or the **Пауза** button |

Collect all five coins without touching the patrol enemy. Three hits end the
run; collecting every coin wins it.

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

## License

Code: MIT — `LICENSE`. Art and assets: CC BY 4.0 — `LICENSE-ART.md`.
Third-party assets are listed in `CREDITS.md`.
