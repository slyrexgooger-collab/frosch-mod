package de.slyrex.frosch.ui.pages;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.config.ClosetSettings.Saved;
import de.slyrex.frosch.cosmetic.Outfit;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.TextField;
import de.slyrex.frosch.ui.Ui;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/** Saved outfits: one click changes everything at once. Below them some ideas to start with. */
final class ClosetOutfits {
    private static final int TILE = 108, GAP = 6;
    /** Name and look, see Outfit.text(). The last word of a look says the styles, one sign for each place. */
    private static final String[][] IDEAS = {
            {"Frog king", "frog,frogking,backpack,frog,frogs__footprints,stomp__000001,4ade80"},
            {"The End", "ender,dragonhead__ender,ender,dragon,portal__portal,dragon__0003111,b197fc"},
            {"Christmas", "winter,santa__beard,,snowman,winter__ice,anvil__0000433,fb7185"},
            {"Cherry grove", "cherry_hill,flowers__kitsune,butterfly,dragon,sakura__leaves,tree__420601,f9a8d4"},
            {"Samurai", "last_ronin,samurai__oni,katanas,fox,swords__leaves,slash__1000122,fb7185"},
            {"Deep sea", "deepsea,turtle__diver,shell,axolotl,bubbles__bubbles,shark__20031,60a5fa"},
            {"Nether", "lava,horns__flames,dragon,slime,inferno__fire,meteor__0101,fdba74"},
            {"Outer space", "galaxy,space,jetpack,ufo,planets__stardust,ufo__000104,b197fc"},
            {"Honey farm", "summer_sky,beanie,butterfly,bee,butterflies__flowers,confetti__6000611,fcd34d"},
            {"Haunted house", "haunted_night,pumpkin,bones,ghost,ghosts__ghost,reaper__0001414,fdba74"}};

    /** One of the ideas, ready to be put on. */
    private record Idea(String name, Outfit outfit) {
    }

    private final ClosetStage stage;
    private final List<Idea> ideas = new ArrayList<>();
    private final Map<Object, ClosetDoll> dolls = new IdentityHashMap<>();
    private final TextField name = new TextField("Name", 24).enter(() -> Ui.focus(null));
    /** The outfit whose name is being changed. */
    private Saved editing;

    ClosetOutfits(ClosetStage stage) {
        this.stage = stage;
        for (String[] i : IDEAS) {
            Outfit o = Outfit.read(i[1]);
            if (o != null) ideas.add(new Idea(i[0], o.withColor(Gfx.ACCENT & 0xFFFFFF)));
        }
    }

    /** Draws the page and returns the y below it. */
    int draw(int x, int y, int w) {
        if (editing != null && !name.focusedNow()) named();
        int cut = Math.min(118, (w - 6) / 2);
        Ui.primary(x, y, cut, 20, Icon.SAVE, "Save this look", () -> {
            Saved s = Closet.save();
            rename(s);
            // whoever types nothing keeps the name it got
            if (s != null) name.clear();
        });
        Ui.button(x + cut + 6, y, cut, 20, Icon.DOWNLOAD, "Paste a code", () -> {
            if (Closet.paste() != null) Ui.note("New outfit");
        });
        Ui.tip(x + cut + 6, y, x + 2 * cut + 6, y + 20, "Friends get a code from you with the share button of an outfit");
        y += 28;
        List<Saved> mine = Closet.outfits();
        int cols = Math.max(2, (w + GAP) / 80);
        float tw = (w - GAP * (cols - 1)) / (float) cols, in = Anim.fresh("closetOutfits", this, 0.4f);
        if (mine.isEmpty()) y = Ui.empty(x, y, w, Icon.SHIRT, "Save what you wear and change your whole look with one click");
        // a click can change the list while it is drawn
        for (int i = 0; i < mine.size(); i++) {
            Saved s = mine.get(i);
            float tx = x + i % cols * (tw + GAP);
            int ty = y + i / cols * (TILE + GAP);
            if (!Ui.visible(ty, ty + TILE)) continue;
            float a = tile(s, s == editing ? "" : s.name, Closet.outfit(s), s.cape, tx, ty, tw, Anim.wave(in, i % cols + i / cols));
            if (s == editing) name.draw(tx + 3, ty + TILE - 21, tw - 6);
            tools(s, tx, ty, tw, a);
        }
        y += (mine.size() + cols - 1) / cols * (TILE + GAP);
        y = Ui.section(x, y + 6, w, "Ideas to start with");
        for (int i = 0; i < ideas.size(); i++) {
            int ty = y + i / cols * (TILE + GAP);
            if (Ui.visible(ty, ty + TILE)) tile(ideas.get(i), ideas.get(i).name, ideas.get(i).outfit, "", x + i % cols * (tw + GAP), ty, tw, Anim.wave(in, i % cols + 2));
        }
        return y + (ideas.size() + cols - 1) / cols * (TILE + GAP);
    }

    /** A doll with everything on. Returns how much the mouse is on it. */
    private float tile(Object key, String title, Outfit outfit, String ownCape, float x, int y, float w, float in) {
        boolean on = Closet.wears(outfit, ownCape);
        float a = Ui.surface(Anim.id("closetOutfit", System.identityHashCode(key)), x, y, x + w, y + TILE, 8, on), cx = x + w / 2, old = Gfx.fade(in);
        Ui.clip(x + 1, y + 1, x + w - 1, y + TILE - 1);
        Gfx.ellipse(cx, y + TILE - 22, 17, 3.5f, 0x40000000);
        dolls.computeIfAbsent(key, k -> new ClosetDoll()).draw(outfit, cx, y + TILE - 22, 46 * (0.7f + 0.3f * in), 24 + 50 * a * (float) Math.sin(Anim.time() * 1.2f), a > 0.02f);
        Ui.unclip();
        float text = w - (on ? 18 : 8);
        Gfx.smallCentered(Gfx.clipSmall(title, text), cx + (on ? 5 : 0), y + TILE - 13, on ? Gfx.ACCENT : Gfx.TEXT);
        if (on && !title.isEmpty()) Icon.CHECK.draw(cx - Math.min(text, Gfx.smallWidth(title)) / 2 - 2, y + TILE - 10, 7, Gfx.ACCENT);
        Gfx.unfade(old);
        if (Ui.over(x, y, x + w, y + TILE)) stage.tryOn(outfit, title.isEmpty() ? "Your look" : title, on ? "You wear this" : "Click to wear it");
        if (!on) Ui.hit(x, y, x + w, y + TILE, () -> Closet.use(outfit, ownCape));
        return a;
    }

    /** What can be done with a saved outfit, while the mouse is on it. */
    private void tools(Saved s, float x, int y, float w, float a) {
        if (a < 0.02f) return;
        float old = Gfx.fade(a), step = Math.min(18, (w - 4) / 4), at = x + (w - 4 * step) / 2;
        Gfx.round(x + 1, y + 1, x + w - 1, y + 24, 7, 0, 0xD0061210, 0x00061210);
        Ui.iconButton(at, y + 2, step, Icon.PENCIL, "Change the name", () -> rename(s));
        Ui.iconButton(at + step, y + 2, step, Icon.SAVE, "Put what you wear now into this outfit", () -> {
            Closet.update(s);
            Ui.note("Saved");
        });
        Ui.iconButton(at + 2 * step, y + 2, step, Icon.SHARE, "Copy it as a code for friends", () -> Closet.share(s));
        Ui.deleteButton(at + 3 * step, y + 2 - (18 - step) / 2, s, "Delete", () -> Closet.delete(s));
        Gfx.unfade(old);
    }

    private void rename(Saved s) {
        if (s == null) return;
        if (editing != null) named();
        editing = s;
        name.set(s.name);
        Ui.focus(name);
    }

    /** The field was left: an empty name stays the old one. */
    private void named() {
        if (!name.trimmed().isEmpty()) editing.name = name.trimmed();
        editing = null;
        FroschConfig.save();
    }
}
