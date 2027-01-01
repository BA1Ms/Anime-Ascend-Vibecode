# Anime Ascend (Fabric, Minecraft Java 26.3)

Status: first version, NOT yet compiled or tested in game.

## Build
1. Install JDK 25.
2. In this folder run `./gradlew build` (Windows: `gradlew.bat build`).
3. Put `build/libs/animeascend-0.1.0.jar` and Fabric API for 26.3 in your `mods` folder (Fabric Loader 0.19.5+).

## Play
- K: skill tree and character select. R: power wheel. G: cast the selected power.
- Kill mobs for XP (100 XP per level). Some nodes need a boss kill first.
- Level and boss kills are shared; each character's points and unlocks are separate.
- Gear is in the "Anime Ascend" creative tab (no crafting recipes yet).
- Holding a mod weapon: +25% power damage. Full training outfit: Resistance.

## Extend
Characters and balance are all in `Roster.java`.
