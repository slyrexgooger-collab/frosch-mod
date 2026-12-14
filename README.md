# 🐸 Frosch Mod

A green, glass-style client mod for **Minecraft Java 1.21.11 (Fabric)**, made for the RingSmp server.

**made by Slyrex**

## Download

Get the latest `.jar` from the [Releases](../../releases) page.

## Installation

1. Install the [Fabric Loader](https://fabricmc.net/use/) for Minecraft 1.21.11.
2. Download [Fabric API](https://modrinth.com/mod/fabric-api) for 1.21.11.
3. Put `frosch-mod-1.2.0+mc1.21.11.jar` and the Fabric API jar into `%appdata%\.minecraft\mods`.
4. Start Minecraft with the Fabric profile and press **Right Shift** to open the menu.

## Features

**Chat**
- Second chat window ("Frosch Chat"), private messages as their own chat
- Ad filter, highlighted mentions with sound, timestamps
- Color codes and gradients with templates
- Emotes: type `:heart:` and it is sent as ❤
- TPA guard: warns about teleport requests from strangers

**PvP & Looks**
- Texture mixer: pick a style for every main item (Frosch colors, gradients, Slyrex effects, generated suns or your own packs); changes apply automatically when you close the menu
- Online pack browser (Modrinth): download packs with one click, duplicates are hidden, X-ray packs are blocked
- Hit color, totem pop colors, sky color
- Custom crosshair, particle and effect toggles, sound muffler
- Fight kits: see what is missing from your saved kit

**Extras**
- HUD with FPS, coordinates, time, totem counter, armor and giveaway countdown
- Armor and tool durability warnings
- Money tracker (from chat messages), map art planner, calculator with k/m/b, to-dos
- Daily 10m giveaway from December 14 to 24, only for Frosch Mod players: you are entered automatically once a day when you play on RingSmp, the winner is drawn automatically (server code in `giveaway-server/`)

## Fair play

The mod is client-side only and follows the RingSmp rules: no macros, no radar, no freecam,
no inventory or movement mods and no health display of other players.
Messages and commands are only sent when you click or press Enter yourself.

## Building

Requires JDK 21.

```
./gradlew build
```

The jar is created in `build/libs/`.

## Credits

- Font: [Inter](https://rsms.me/inter/) by Rasmus Andersson, SIL Open Font License 1.1
  (`src/main/resources/assets/froschmod/font/inter_license.txt`)
