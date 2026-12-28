package de.slyrex.frosch.ui.pages;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.FroschConfig.Look;
import de.slyrex.frosch.config.ClosetSettings.Saved;
import de.slyrex.frosch.cosmetic.Acts;
import de.slyrex.frosch.cosmetic.Outfit;
import de.slyrex.frosch.feature.BuddyCare;
import de.slyrex.frosch.feature.Hotkeys;
import de.slyrex.frosch.feature.MyLooks;
import de.slyrex.frosch.feature.Profiles;
import de.slyrex.frosch.feature.Profiles.Profile;
import de.slyrex.frosch.ui.FroschScreen;
import de.slyrex.frosch.ui.HudEditorScreen;
import de.slyrex.frosch.ui.Icons;
import de.slyrex.frosch.ui.Module;
import de.slyrex.frosch.ui.pages.QuickSwitches.Quick;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BooleanSupplier;

/**
 * Everything an own key, the wheel or a rule can do. These are only things of this mod: nothing in here may ever click, type, move or
 * send something in the game.
 */
public final class Actions {
    public enum Group {
        PROFILES("Profiles"), SWITCHES("Switches"), LOOKS("Looks"), OUTFITS("Outfits"), PAGES("Pages"), BUDDY("Buddy");

        public final String title;

        Group(String title) {
            this.title = title;
        }
    }

    /** id is saved, for example "switch:hud". on says if it is on right now; it is null for things that are never on. */
    public record Action(String id, Group group, String title, String about, ItemStack icon, BooleanSupplier on, Runnable run) {
        public boolean isOn() {
            return on != null && on.getAsBoolean();
        }
    }

    private static final Map<String, Action> OTHERS = new LinkedHashMap<>();
    private static final ItemStack SHIRT = Icons.of(Items.LEATHER_CHESTPLATE), NOTE = Icons.of(Items.NOTE_BLOCK);

    static {
        other("next", Group.PROFILES, "Next profile", "Goes through your profiles one by one", Items.ARROW, () -> {
            Profile p = Profiles.next();
            if (p == null) say("You have no profiles yet", Module.PROFILES.stack());
            else say(p.name, Profiles.icon(p));
        });
        other("undo", Group.PROFILES, "Undo", "Back to before the last profile", Items.RECOVERY_COMPASS, () -> {
            say(Profiles.canUndo() ? "Back to before " + Profiles.undoes() : "Nothing to undo", Module.PROFILES.stack());
            Profiles.undo();
        });
        other("dice", Group.OUTFITS, "Random outfit", "Something new in every place that is not locked", Items.GOLDEN_HELMET, () -> {
            Closet.load();
            Closet.random();
        });
        other("editor", Group.PAGES, "Move the HUD", "Opens the editor of the HUD", Items.CLOCK, () -> Minecraft.getInstance().gui.setScreen(new HudEditorScreen(null)));
    }

    private Actions() {
    }

    private static void other(String id, Group group, String title, String about, Item icon, Runnable run) {
        OTHERS.put(id, new Action("do:" + id, group, title, about, Icons.of(icon), null, run));
    }

    private static void say(String what, ItemStack icon) {
        Hotkeys.say(what, "", icon);
    }

    // ---------- finding ----------

    /** Everything there is in a group right now. */
    public static List<Action> of(Group group) {
        FroschConfig c = FroschConfig.get();
        List<Action> out = new ArrayList<>();
        switch (group) {
            case PROFILES -> Profiles.list().forEach(p -> out.add(of(p)));
            case SWITCHES -> QuickSwitches.ALL.values().forEach(q -> out.add(of(q)));
            case LOOKS -> c.looks.forEach(l -> out.add(of(l)));
            case OUTFITS -> c.closet.outfits.stream().filter(s -> s != null && s.name != null && read(s) != null).forEach(s -> out.add(of(s)));
            case PAGES -> {
                for (Module m : Module.values()) out.add(of(m));
            }
            case BUDDY -> {
                for (Acts.Trick t : Acts.Trick.values()) out.add(of(t));
            }
        }
        for (Action a : OTHERS.values()) if (a.group == group) out.add(a);
        return out;
    }

    /** What a rule can use: all profiles, looks and outfits. */
    static List<Action> forRules() {
        List<Action> out = new ArrayList<>();
        for (Group g : List.of(Group.PROFILES, Group.LOOKS, Group.OUTFITS)) out.addAll(of(g));
        out.removeAll(OTHERS.values());
        return out;
    }

    /** The action with this id, or null when it is gone, for example because the look was deleted. */
    public static Action get(String id) {
        int cut = id.indexOf(':');
        String kind = cut < 0 ? "" : id.substring(0, cut), name = id.substring(cut + 1);
        switch (kind) {
            case "profile" -> {
                Profile p = Profiles.byId(name);
                return p == null ? null : of(p);
            }
            case "switch" -> {
                Quick q = QuickSwitches.ALL.get(name);
                return q == null ? null : of(q);
            }
            case "look" -> {
                Look l = MyLooks.byKey(name);
                return l == null ? null : of(l);
            }
            case "outfit" -> {
                for (Saved s : FroschConfig.get().closet.outfits) if (s != null && name.equals(s.name) && read(s) != null) return of(s);
            }
            case "page" -> {
                for (Module m : Module.values()) if (m.name().equals(name)) return of(m);
            }
            case "trick" -> {
                for (Acts.Trick t : Acts.Trick.values()) if (t.name().equals(name)) return of(t);
            }
            default -> {
                return kind.equals("do") ? OTHERS.get(name) : null;
            }
        }
        return null;
    }

    public static void run(String id) {
        Action a = get(id);
        if (a != null) a.run.run();
        else say(id.isEmpty() ? "This key does nothing yet" : "What this key did is gone", Module.HOTKEYS.stack());
    }

    // ---------- the kinds ----------

    private static Action of(Profile p) {
        ItemStack icon = Profiles.icon(p);
        return new Action("profile:" + p.id, Group.PROFILES, p.name, "Press it again to go back to what you had", icon,
                () -> Profiles.current() == p && Profiles.changes(p) == 0, () -> {
            boolean back = Profiles.current() == p && Profiles.changes(p) == 0 && Profiles.canUndo();
            if (back) Profiles.undo();
            else Profiles.use(p);
            Hotkeys.say(p.name, back ? "off" : "on", icon);
        });
    }

    private static Action of(Quick q) {
        return new Action("switch:" + q.id(), Group.SWITCHES, q.title(), q.about(), q.icon(), q::on, () -> {
            q.set(!q.on());
            Hotkeys.say(q.title(), q.on() ? "on" : "off", q.icon());
        });
    }

    /** Looks say themselves what they did. */
    private static Action of(Look l) {
        return new Action("look:" + MyLooks.key(l), Group.LOOKS, l.name, "Press it again to go back to what you had", MyLooks.icon(l), () -> MyLooks.active(l), () -> {
            if (MyLooks.active(l) && MyLooks.canUndo()) MyLooks.undo();
            else MyLooks.use(l);
        });
    }

    private static Outfit read(Saved s) {
        return s.look == null ? null : Outfit.read(s.look);
    }

    private static Action of(Saved s) {
        String cape = s.cape == null ? "" : s.cape;
        return new Action("outfit:" + s.name, Group.OUTFITS, s.name, "Puts on this outfit", SHIRT, () -> Closet.wears(Closet.outfit(s), cape), () -> {
            Closet.use(Closet.outfit(s), cape);
            say(s.name, SHIRT);
        });
    }

    private static Action of(Module m) {
        return new Action("page:" + m.name(), Group.PAGES, m.title, m.sub, m.stack(), null, () -> {
            if (!FroschScreen.phone(m)) Minecraft.getInstance().gui.setScreen(FroschScreen.at(m, null));
        });
    }

    private static Action of(Acts.Trick t) {
        return new Action("trick:" + t.name(), Group.BUDDY, t.title, "Your buddy learns it at level " + t.level, NOTE, null, () -> {
            if (BuddyCare.pal() == null) say("Put on a buddy first", Module.BUDDY.stack());
            else BuddyCare.trick(t.ordinal());
        });
    }
}
