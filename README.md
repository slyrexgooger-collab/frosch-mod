# 🐸 Frosch Mod

A green, glass-style client mod for **Minecraft Java 1.21.11 (Fabric)**, made for the RingSmp server.

**made by Slyrex**

## Download

Get the latest `.jar` from the [Releases](../../releases) page.

## Installation

1. Install the [Fabric Loader](https://fabricmc.net/use/) for Minecraft 1.21.11.
2. Download [Fabric API](https://modrinth.com/mod/fabric-api) for 1.21.11.
3. Put `frosch-mod-2.0.0+mc1.21.11.jar` and the Fabric API jar into `%appdata%\.minecraft\mods`.
4. Start Minecraft with the Fabric profile. Press **Right Shift** or click the frog button in the
   top left of the title screen or pause menu to open the menu.

## New in 2.0

- New menu with a sidebar, search, 10 accent colors, animations and click sounds.
  It adapts to your GUI scale.
- **15 starter packs**: on the first start the mod downloads hand-picked packs from Modrinth
  into your resourcepacks folder. Switch between them with one-click looks (PvP, Clean, HD,
  Vanilla) or turn single packs on and off.
- Keystrokes with clicks per second
- Block outline in any color and width, also as a rainbow
- Frosch cape: a cape in six styles that only you can see
- Move the HUD and the keystrokes with the mouse
- Notifications, and a frog button on the title screen and in the pause menu

## Features

**Looks**
- Starter packs and one-click looks (see below)
- Texture mixer: pick a style for every main item (Frosch colors, gradients, Slyrex effects,
  generated suns or your own packs); changes apply when you close the menu
- Online pack browser (Modrinth): download packs with one click, X-ray and fullbright packs are blocked
- Hit color, totem pop colors, sky color, custom crosshair, block outline, Frosch cape
- Particle and effect toggles

**PvP**
- HUD with FPS, coordinates, time, totem counter, armor and giveaway countdown
- Armor and tool durability warnings
- Keystrokes with clicks per second
- Fight kits: see what is missing from your saved kit
- Sound muffler

**Chat**
- Second chat window ("Frosch Chat"), private messages as their own chat
- Ad filter, highlighted mentions with sound, timestamps
- Color codes and gradients with templates
- Emotes: type `:heart:` and it is sent as ❤
- TPA guard: warns about teleport requests from strangers

**Extras**
- Money tracker (from chat messages), map art planner, calculator with k/m/b, to-dos, server rules
- Daily 10m giveaway from December 14 to 24, only for Frosch Mod players: you are entered
  automatically once a day when you play on RingSmp, the winner is drawn automatically
  (server code in `giveaway-server/`)

## Starter packs

The packs are **not** part of the mod. On the first start they are downloaded from their
Modrinth pages into your resourcepacks folder. They belong to their authors. You can turn the
download off in the menu under *Settings*. If an update by its author breaks a pack so that
Minecraft cannot read it, the menu marks it and the mod does not turn it on.

| Group | Pack | Author |
|---|---|---|
| PvP | [Low Shield](https://modrinth.com/resourcepack/low-shield-pack) | Oculie |
| PvP | [Small Totem Pop](https://modrinth.com/resourcepack/small-totem-pop) | JanCantCode |
| PvP | [PvP Swords](https://modrinth.com/resourcepack/short-pvp-swords) | achrp |
| PvP | [Mini Items](https://modrinth.com/resourcepack/mini-items-pack) | ewanhowell5195 |
| PvP | [Almost Vanilla Potions](https://modrinth.com/resourcepack/almost-vanilla-potions) | Delled |
| Clean look | [Default Dark Mode](https://modrinth.com/resourcepack/default-dark-mode) | nebulr |
| Clean look | [Better Leaves](https://modrinth.com/resourcepack/better-leaves) | Motschen |
| Clean look | [Fast Better Grass](https://modrinth.com/resourcepack/fast-better-grass) | Fabulously Optimized |
| Clean look | [Even Better Enchants](https://modrinth.com/resourcepack/even-better-enchants) | mythitorium |
| Clean look | [Visual Armor Trims](https://modrinth.com/resourcepack/visual-armor-trims) | thanos |
| Texture styles | [Bare Bones](https://modrinth.com/resourcepack/bare-bones) | RobotPants |
| Texture styles | [Faithful 32x](https://modrinth.com/resourcepack/faithful-32x) | Faithful Resource Pack |
| Texture styles | [Spunky PvP](https://modrinth.com/resourcepack/spunky-pvp-texture-pack) | spunkyinsaan |
| Texture styles | [Fresh Weapons & Tools](https://modrinth.com/resourcepack/fresh-weapons-and-tools) | BlueHDGaming |
| Texture styles | [Eating Animation](https://modrinth.com/resourcepack/eating-animation-resourcepack) | ThatCuteOne |

## Fair play

The mod is client-side only and follows the RingSmp rules: no macros, no radar, no freecam,
no x-ray or fullbright, no inventory or movement mods and no health display of other players.
The keystrokes only show your own keys, and the cape is only visible to you.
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
- Starter packs: see the table above. They are downloaded from Modrinth and belong to their authors.
