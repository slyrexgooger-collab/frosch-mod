# 🐸 Frosch Mod

A client mod for **Minecraft Java (Fabric)**: crowns, wings, buddies, animated capes, textures, a
compass, a calculator in your inventory, player check, emojis and more, all in one menu.

**made by Slyrex**

## Download

Get the `.jar` for your version from the [Releases](../../releases) page. There is one for
1.21.11, 26.1, 26.2, 26.3 and 26.4.

## Installation

1. Install the [Fabric Loader](https://fabricmc.net/use/) for your Minecraft version.
2. Download [Fabric API](https://modrinth.com/mod/fabric-api) for the same version.
3. Put the Frosch Mod jar and the Fabric API jar into `%appdata%\.minecraft\mods`.
4. Start Minecraft with the Fabric profile. Press **Right Shift** or click the frog button in the
   top left of the title screen or pause menu to open the menu.

## New in 3.1

- **Hats sit close to the head**, on bare heads and on skins with hair, hoods or caps. They move up a
  little when you wear a helmet, a pumpkin or a mob head.
- **Faster**: a crowd of 24 players with every cosmetic on needs about 15 % less time per frame, and
  the menu leaves far less garbage in the memory.
- The Royal set has a new winged crown, a cut ruby and a crown shield.
- On 26.1 to 26.4 the texture packs page now loads packs for your Minecraft version, not for 1.21.11.

## New in 3.0

- **New menu**: a frog pond at night. The frog jumps to the page you open, every click makes rings
  on the water, and every page shows a small moving picture of what it does. Start typing anywhere
  to search. Text fields are written from scratch and keep working after every click.
- **Cosmetics**: 22 crowns and hats, 14 pairs of wings, 16 buddies that fly next to you, 17 auras and
  16 kill effects, all moving and in 3D. Point at one in the menu and your figure tries it on.
  **Everybody with the mod sees what you wear, your cape too.**
- **Calculator in your inventory**: unfold it next to your inventory or a chest and click the keys.
  It knows `k`, `m` and `b`, stacks and shulkers, remembers your last results, and adds the price
  of an item when you point at it and press `+`. You can drag it anywhere.
- **Player check**: look up a player before you trade. Votes now have a reason (scammed a trade,
  TPA trap, fair trade, ...), nobody can see who voted, and the mod warns you when somebody with bad
  votes writes you or wants to teleport.
- **Compass** at the top of the screen, with your saved places and the place where you died.
- **12 new animated capes** (galaxy, koi pond, soul fire, neon drive, ...), and your own picture or
  gif as a cape: drop the file onto the menu.
- **New crosshairs**: 13 shapes, or paint your own and share it as a code.
- **Emojis**: click to copy, collect several at once, or pick them with the button next to the chat.
- **To-dos and timers** on your screen while you play, and the timers ring.
- **Zoom** key (C), a look into **shulker boxes**, food values, effect times, ping and play time in
  the HUD.
- Every part of the HUD can be moved and resized with the mouse.

## Features

**Looks**
- Texture packs: one-click looks (PvP, Clean, HD, Vanilla) and 15 starter packs from Modrinth
- Texture mixer: pick a style for every main item (Frosch Originals, colors, gradients, crew packs
  or your own packs), with 3D previews
- 85 cosmetics (hats, wings, buddies, auras, kill effects) and 42 animated capes
- Item model (size and position in your hand and on the ground)
- Hit color, totem colors, sky color, custom skies in the OptiFine format without OptiFine
- Particles, fire and totem animation

**PvP**
- Crosshair, compass, HUD, keystrokes with clicks per second, block outline, zoom
- Warnings for armor and tools, fight kits (see what is missing from your kit), quieter sounds

**Chat**
- Private messages as their own chat, second chat window, ad filter, mentions with a sound
- Emojis and shortcuts: type `:heart:` and it is sent as ❤
- Player check and warnings about teleport requests
- Color codes and gradients

**Tools**
- Calculator, places, to-dos and timers, map art planner
- Item info: durability, food, shulker contents, and the AH and order prices you saw on your server

## Frosch Originals

Pixel art drawn for the Frosch Mod, pixel by pixel. The pictures are drawn by the mod's own
code (`src/main/java/de/slyrex/frosch/art/`) when you pick them in the texture mixer, so no
image files from other packs are used. Swords and tools come in all seven tiers (wood, stone,
copper, iron, gold, diamond, netherite), each with its own colors.

| Item | PvP set | Frosch set | Crystal set | Royal set | Extra |
|---|---|---|---|---|---|
| Swords | Duel blade | Lily blade (frog-head guard) ▶ | Shard blade (gem colors per tier) ▶ | Royal sabre (gold and ruby) ▶ | Katana ▶, Short blade ▶ |
| Pickaxes | Duel pick | Lily pick ▶ | Shard pick ▶ | Crown pick ▶ | |
| Axes | Duel axe | Lily axe ▶ | Shard axe ▶ | Crown axe ▶ | |
| Shovels | Duel spade | Lily spade ▶ | Shard spade ▶ | Crown spade ▶ | |
| Totem | Clean totem | Frog king ▶ | Crystal heart ▶ | Winged crown ▶ | Phoenix ▶ |
| Ender pearl | Clear pearl | Frog eye ▶ | Galaxy ▶ | Ringed planet ▶ | |
| Golden apple | Shiny apple | Lily apple ▶ | Gem apple ▶ | Golden heart ▶ | |
| Potions | Clear bottles | Frog flask ▶ | Crystal vial ▶ | Royal flask ▶ | |
| End crystal | Clean crystal | Frog core | Prism | Cut ruby | |
| Shield | Duel shield | Frog shield | Ice shield | Crown shield | |
| Hotbar | Clean | Lily | Glass | Gold | |
| Enchant glint | Soft glint | Leaf shimmer | Prism | Gold dust | |

▶ = animated. These are normal Minecraft texture animations (a column of frames plus an
`.mcmeta` file), so they cost almost nothing. Minecraft cannot animate end crystal and shield
textures, so those stay still. The PvP set stays still on purpose.

Potions keep their effect colors. Banner patterns still show on the shield. If another pack
gives potions or other items their own models, Frosch Mix puts the normal item model back for
the items you gave a Frosch Original, so the new texture is really used.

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

## What the mod does not do

The mod is client-side only: no macros, no radar, no freecam, no x-ray or fullbright, no inventory or
movement mods and no health display of other players. Some crew packs in the texture mixer have
glowing ores or see-through textures, and you only get those when you pick them.

The keystrokes only show your own keys, the compass only shows your own places, and the calculator
never touches an item. Cosmetics are only pictures: nothing is drawn on invisible players or through
walls, the aura of others goes away while they sneak, and you still see the real elytra of others.
Messages and commands are only sent when you click or press Enter yourself.

## What the mod sends

The mod talks to the Frosch server (`server/`) and to Modrinth for the starter packs.
Whatever you send to the Frosch server is signed by your Minecraft account, so nobody can do it in
your name. Your password or login never leaves your computer.

- **Cosmetics**: your account id, the names of the things you wear and your menu color, so others can
  see them. Nothing is sent while you wear nothing. Your own cape pictures are never sent. You can
  turn it off under *Cosmetics → Options*. What was sent is deleted after 45 days without playing.
- **Player check**: the name you look up, and your vote if you give one. Nobody can see who voted.

## Building

Requires JDK 21 (branch `main`, Minecraft 1.21.11) or JDK 25 (branches `mc-26.1` to `mc-26.4`).

```
./gradlew build
```

The jar is created in `build/libs/`.

## Credits

- Font: [Inter](https://rsms.me/inter/) by Rasmus Andersson, SIL Open Font License 1.1
  (`src/main/resources/assets/froschmod/font/inter_license.txt`)
- Starter packs: see the table above. They are downloaded from Modrinth and belong to their authors.
- Crew packs and crew capes (`src/main/resources/crew/`): made by Slyrex and friends.
