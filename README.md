# 🐸 Frosch Mod

A green, glass-style client mod for **Minecraft Java 1.21.11 (Fabric)**, made for the RingSmp server.

**made by Slyrex**

## Download

Get the latest `.jar` from the [Releases](../../releases) page.

## Installation

1. Install the [Fabric Loader](https://fabricmc.net/use/) for Minecraft 1.21.11.
2. Download [Fabric API](https://modrinth.com/mod/fabric-api) for 1.21.11.
3. Put `frosch-mod-2.1.1+mc1.21.11.jar` and the Fabric API jar into `%appdata%\.minecraft\mods`.
4. Start Minecraft with the Fabric profile. Press **Right Shift** or click the frog button in the
   top left of the title screen or pause menu to open the menu.

## New in 2.1.1

- Giveaway: players who join RingSmp with the old address `valeqs.de` are now entered too.
  Before, the mod did not recognize that address and nobody using it was counted.

## New in 2.1

- **Frosch Originals**: 51 hand-drawn texture designs made by the mod itself. They are new
  drawings, not recolors of the vanilla textures (see below).
- Four sets, PvP, Frosch, Crystal and Royal: one click in the texture mixer gives every item
  the same style.
- **PvP set**: shapes close to vanilla, so nothing looks strange in a fight, but every texture
  is drawn new: crisp outlines, a bright edge, a gem in the sword guard, bigger potion windows
  and a calm glint. It stays still on purpose.
- **Animated originals**: 27 designs move. Light runs over blades and tools, the frog guard and
  the frog king blink (the king also sticks out its tongue), the crystal heart beats, the
  winged ring flaps its wings, the phoenix burns, the galaxy pearl turns, the planet turns
  with a storm on it, and bubbles rise in the potions. The mixer plays them in its previews.
- New hotbars with ornaments: frog eyes on the Lily selection, cut gems on Glass, a crown and
  rubies on Gold. They stay on the slot borders, so items are never covered.
- **Crew packs**: 658 texture packs made by Slyrex and friends are built into the mod. Pick
  them for single items in the texture mixer (badge and filter "Crew"). Packs with small
  totems, pearls or XP bottles bring their own models along.
- **Custom skies without OptiFine**: the mod draws sky packs in the OptiFine format itself
  (`optifine/sky/world0`): layers fade in and out over the day, turn with the sun and use the
  OptiFine blend modes. The 28 crew sky packs are in the mixer under "Sky box" (their pictures
  are scaled down to 1024 pixels per side to keep the mod small), and your own OptiFine sky
  packs work too when you turn them on. The "replace" blend fades softly instead of switching.
- **24 animated crew capes** in the cape menu. The cape you wear moves, also on your elytra.
- New mixer categories: TNT & minecart, spears, trident, mace & wind charge, XP bottles,
  stone, ores, rails, crosshair, hearts & hunger, menus and font.
- New mixer filters (Original, Slyrex, Colors, Crew, Packs), sharper previews in the mixer.
- **3D previews in the mixer**: things look the way they do in the game. End crystals float
  and turn, blocks are turning cubes, armor sits on a figure, shields and elytra are models,
  and items show their own picture with a little thickness and a slow sway.
- **AH checker** for RingSmp: when you look through `/ah` or the orders menu, the mod notes the
  cheapest AH price and the best order price of each item. Hover over an item anywhere to see
  them (price each, for the whole stack, and how old the price is). It only reads what is on
  your screen; nothing is clicked or sent. The prices are saved in
  `config/froschmod-prices.json`.
- Giveaway: the server is also found when its address says "ringmc", the entry check retries
  when Mojang does not answer, and a failed entry is shown in chat once a day.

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
- Texture mixer: pick a style for every main item (Frosch Originals, Frosch colors, gradients,
  Slyrex effects, generated suns, crew packs or your own packs); changes apply when you close the menu
- Online pack browser (Modrinth): download packs with one click, X-ray and fullbright packs are blocked
- Hit color, totem pop colors, sky color, custom crosshair, block outline, Frosch cape
  (6 styles and 24 animated crew capes)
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
  (server code in `giveaway-server/`, with a password-protected overview at `/admin`)

## Frosch Originals

Pixel art drawn for the Frosch Mod, pixel by pixel. The pictures are drawn by the mod's own
code (`src/main/java/de/ringsmp/frosch/art/`) when you pick them in the texture mixer, so no
image files from other packs are used. Swords and tools come in all seven tiers (wood, stone,
copper, iron, gold, diamond, netherite), each with its own colors.

| Item | PvP set | Frosch set | Crystal set | Royal set | Extra |
|---|---|---|---|---|---|
| Swords | Duel blade | Lily blade (frog-head guard) ▶ | Shard blade (gem colors per tier) ▶ | Ring sabre (gold and ruby) ▶ | Katana ▶, Short blade ▶ |
| Pickaxes | Duel pick | Lily pick ▶ | Shard pick ▶ | Crown pick ▶ | |
| Axes | Duel axe | Lily axe ▶ | Shard axe ▶ | Crown axe ▶ | |
| Shovels | Duel spade | Lily spade ▶ | Shard spade ▶ | Crown spade ▶ | |
| Totem | Clean totem | Frog king ▶ | Crystal heart ▶ | Winged ring ▶ | Phoenix ▶ |
| Ender pearl | Clear pearl | Frog eye ▶ | Galaxy ▶ | Ringed planet ▶ | |
| Golden apple | Shiny apple | Lily apple ▶ | Gem apple ▶ | Golden heart ▶ | |
| Potions | Clear bottles | Frog flask ▶ | Crystal vial ▶ | Royal flask ▶ | |
| End crystal | Clean crystal | Frog core | Prism | Ruby ring | |
| Shield | Duel shield | Frog shield | Ice shield | Ring shield | |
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
- Crew packs and crew capes (`src/main/resources/crew/`): made by Slyrex and friends.
