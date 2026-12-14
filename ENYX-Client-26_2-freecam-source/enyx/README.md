# ENYX Client 1.0.0 (Fabric, Minecraft 26.2)

**Status: source code, not yet compiled against Minecraft and not tested in game.**
No JAR is included. Build it with one of the options below. If the build fails or the game
crashes, keep the error text / `logs/latest.log` so it can be fixed.

## Build the JAR
**Option A, nothing to install:** put this folder in a new GitHub repository (include the hidden
`.github` folder), open **Actions > Build ENYX**, run it, and download `enyx-client-jar`.

**Option B, on your PC:** install JDK 25, then in this folder run `gradlew.bat build`
(Windows) or `./gradlew build` (macOS/Linux). The first run downloads Gradle and Minecraft.

Either way the mod is `enyx-client-1.0.0.jar` (from `build/libs`).

## Install
1. Install Fabric Loader for Minecraft 26.2 from https://fabricmc.net/use/
2. Put Fabric API for 26.2 and `enyx-client-1.0.0.jar` in your `.minecraft/mods` folder.
3. Start the `fabric-loader-26.2` profile.

## Controls
- **Right Shift**: ClickGUI. Drag headers, right-click a header to collapse, scroll to move all.
- Left-click a module to toggle it, right-click for settings, middle-click (or the "Key:" row)
  to bind a key. Delete clears a bind. Type to search.
- **Profiles** panel: type a name, click "Save as". Click a profile to load, right-click to delete.
- **Client > Theme**: Neon Purple, Crimson, Aqua, Emerald, Christmas, or Custom RGB.
- **Render > HUD Editor**: drag HUD elements.

## Freecam
Open the ClickGUI and use the **Freecam** panel: Enabled, Camera speed (blocks per tick),
Smooth movement and Key (unbound by default; Delete clears it).

WASD moves, Space goes up, Left Shift goes down, the mouse looks around. Your player stays
where it was (gravity and knockback still apply to it) and cannot attack, use or mine while
the camera is away. Freecam turns off on death, respawn, dimension change and disconnect, and
is never restored from a saved profile. It is a cheat module, so the rule below applies.
The camera passes through blocks and only sees chunks your client has loaded.

## Where cheats work
Combat, movement, player modules, ESP, tracers and nametags run in singleplayer (including a
world you open to LAN) and on servers listed in `config/enyx/allowed_servers.txt`. Elsewhere
they show as **locked**. Only list servers you own or that allow cheat clients. HUD,
Fullbright, themes and the FPS optimizer work everywhere.
There is no anti-cheat bypass.

## Known limits
- Reach is reliable in singleplayer; a remote server may reject long-range actions.
- NoFall, Criticals, Fly and Speed depend on the server accepting your movement.
- AntiFire can only stop you burning in singleplayer; elsewhere it punches out nearby fire.
- ESP uses Minecraft's glowing outline, not boxes.
- CPS counts physical mouse presses, not AutoClicker's automatic clicks.
- The FPS optimizer lowers render/simulation distance, entity shadows and clouds. It is not a
  renderer optimisation; use Sodium for that.

## Layout
`src/main/java/dev/enyx/client/`: `module/<category>/` (one file per module), `gui/`,
`config/`, `util/`, `mixin/`.
