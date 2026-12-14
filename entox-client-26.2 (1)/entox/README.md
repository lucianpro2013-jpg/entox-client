# ENTO X CLIENT 0.1.0 (Minecraft Java 26.2, Fabric)

**Status: source only. It has not been compiled or run yet.**

## Build
Install JDK 25, then run `gradlew.bat build` in this folder. The JAR appears in `build/libs/`.
Without a local JDK: push this folder to a GitHub repository, open Actions, and download `entox-jar`.

## Install
1. Install Fabric Loader for 26.2 (fabricmc.net/use/installer).
2. Put the JAR and Fabric API into `%appdata%\.minecraft\mods`.
3. For real FPS gains, also add the 26.2 builds of Sodium and Lithium.

## Use
Right Shift opens the menu in a world. Hold C to zoom. HUD Editor: drag to move, scroll to resize.
Config: `.minecraft/config/entox.json` (edit `text` there for the Custom Text HUD).

PvP: Combo Counter, Reach Display (display only) and Custom Crosshair are off by default. The mod list scrolls.

## Not included yet
Launcher, cosmetics, Freelook, hit color, hit animation,
custom server list and favorites, loading screen, music, fonts, sliders, dropdowns, menu animations.
