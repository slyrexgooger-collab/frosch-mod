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
                    new Group("Crowns", "gold royal diamond fire soulfire ice void halo laurel flowers coincrown"),
                    new Group("Mobs", "frogking creeper shulker turtle pumpkin dragonhead antlers cat bunny horns nest beehive"),
                    new Group("Dress up", "samurai ronin wizard tophat viking pirate cowboy sombrero knight jester space miner chef santa beanie propeller goggles"),
                    new Group("Funny", "headphones storm ufo rainbow propeller mushroom party cake bucket tntbox nest jester pancakes beehive lighthouse bananapeel")),
            Slot.FACE, List.of(
                    new Group("Glasses", "shades round hearts visor vr glasses3d diver coineyes"),
                    new Group("Masks", "oni kitsune plague gas skull ninja bandana knightvisor creeper catface sleepmask"),
                    new Group("Eyes", "laser flames ender patch screen coineyes sleepmask"),
                    new Group("Mouth", "gentleman beard steve gum clown warpaint lollipop fangs bananasmile")),
            Slot.WINGS, List.of(
                    new Group("Creatures", "raven dragon ender swamp phoenix butterfly bones"),
                    new Group("Magic", "angel fairy galaxy neon ice amethyst storm blades leaves mecha bananaleaf"),
                    new Group("Gear", "jetpack tentacles katanas balloons shell backpack shulkerbag guitar banner trident windup fishtank quiver moneybag bananabunch")),
            Slot.BUDDY, List.of(
                    new Group("Animals", "frog bat bee axolotl jellyfish wolf sheep penguin cat duck capybara turtle panda fox parrot armadillo chicken pig rabbit sniffer allay mooshroom goat hamster monkey smokefrog bluesheep"),
                    new Group("Monsters", "dragon slime ghost wither blaze ufo warden bat strider enderman creeper ghast golem"),
                    new Group("Things", "star crystal snowman totem book sword eye chest cloud villager robot saturn flame balloon luckycoin bananapal")),
            Slot.AURA, List.of(
                    new Group("Elements", "inferno soulfire thunder winter bubbles aurora totem"),
                    new Group("Nature", "frogs sakura fireflies koi butterflies roses slimes hearts jungle"),
                    new Group("Magic", "magic dragon rings planets blackhole matrix shield clock ghosts enchant portal swords cards"),
                    new Group("Blocks", "beacon sculk crystals portal redstone music enchant money disco"),
                    new Group("Fun", "train carousel cards disco music money bubbles treasure")),
            Slot.TRAIL, List.of(
                    new Group("Light", "rainbow stardust lightning void music redstone ghost hearts lanterns paint"),
                    new Group("Nature", "fire ice leaves flowers bubbles footprints sculk frogs lilies bananapeels"),
                    new Group("Blocks", "blocks rails coins redstone sculk portal slime ice bills")),
            Slot.KILL, List.of(
                    new Group("Creatures", "stomp dragon frogs shark reaper kraken creeper warden wither ufo angel chicken"),
                    new Group("Weapons", "slash blades mace trident arrows tnt anvil glove"),
                    new Group("Nature", "lightning blackhole meteor tornado ice tree dust portal crystal"),
                    new Group("Party", "firework jackpot confetti gg grave train chicken bowling midas slip")));

    private ClosetGroups() {
    }

    static List<Group> of(Slot slot) {
        return ALL.get(slot);
    }
}
