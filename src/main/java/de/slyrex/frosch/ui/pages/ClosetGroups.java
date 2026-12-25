package de.slyrex.frosch.ui.pages;

import de.slyrex.frosch.cosmetic.Wardrobe.Slot;

import java.util.List;
import java.util.Map;
import java.util.Set;

/** The kinds of things there are for every place, as filters above the list. What is in none of them is only in the full list. */
final class ClosetGroups {
    /** ids: which things belong to it. */
    record Group(String name, Set<String> ids) {
        Group(String name, String ids) {
            this(name, Set.of(ids.split(" ")));
        }
    }

    private static final Map<Slot, List<Group>> ALL = Map.of(
            Slot.HAT, List.of(
                    new Group("Crowns", "gold royal diamond fire soulfire ice void halo laurel flowers"),
                    new Group("Mobs", "frogking creeper shulker turtle pumpkin dragonhead antlers cat bunny horns nest"),
                    new Group("Dress up", "samurai ronin wizard tophat viking pirate cowboy sombrero knight jester space miner chef santa beanie propeller"),
                    new Group("Funny", "headphones storm ufo rainbow propeller mushroom party cake bucket tntbox nest jester")),
            Slot.FACE, List.of(
                    new Group("Glasses", "shades round hearts visor vr glasses3d diver"),
                    new Group("Masks", "oni kitsune plague gas skull ninja bandana knightvisor creeper catface"),
                    new Group("Eyes", "laser flames ender patch screen"),
                    new Group("Beards", "gentleman beard steve gum clown warpaint")),
            Slot.WINGS, List.of(
                    new Group("Creatures", "raven dragon ender swamp phoenix butterfly bones"),
                    new Group("Magic", "angel fairy galaxy neon ice amethyst storm blades leaves mecha"),
                    new Group("Gear", "jetpack tentacles katanas balloons shell backpack")),
            Slot.BUDDY, List.of(
                    new Group("Animals", "frog bat bee axolotl jellyfish wolf sheep penguin cat duck capybara turtle panda fox parrot armadillo chicken pig rabbit sniffer allay enderman"),
                    new Group("Monsters", "dragon slime ghost wither blaze ufo warden bat"),
                    new Group("Things", "star crystal snowman totem book sword eye chest cloud ghast creeper golem villager")),
            Slot.AURA, List.of(
                    new Group("Elements", "inferno soulfire thunder winter bubbles aurora totem"),
                    new Group("Nature", "frogs sakura fireflies koi butterflies roses slimes hearts"),
                    new Group("Magic", "magic dragon rings planets blackhole matrix shield clock ghosts enchant portal swords"),
                    new Group("Blocks", "beacon sculk crystals portal redstone music enchant money disco")),
            Slot.TRAIL, List.of(
                    new Group("Light", "rainbow stardust lightning void music redstone ghost hearts"),
                    new Group("Nature", "fire ice leaves flowers bubbles footprints sculk"),
                    new Group("Blocks", "blocks rails coins redstone sculk portal slime ice")),
            Slot.KILL, List.of(
                    new Group("Creatures", "stomp dragon frogs shark reaper kraken creeper warden wither ufo angel"),
                    new Group("Weapons", "slash blades mace trident arrows tnt anvil glove"),
                    new Group("Nature", "lightning blackhole meteor tornado ice tree dust portal crystal"),
                    new Group("Party", "firework jackpot confetti gg grave")));

    private ClosetGroups() {
    }

    static List<Group> of(Slot slot) {
        return ALL.get(slot);
    }
}
