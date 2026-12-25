package de.slyrex.frosch.ui.pages;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.FroschConfig.Look;
import de.slyrex.frosch.feature.MyLooks;
import de.slyrex.frosch.feature.MyLooks.Part;
import de.slyrex.frosch.feature.StarterPacks;
import de.slyrex.frosch.feature.TextureMixer;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Icons;
import de.slyrex.frosch.ui.Scroll;
import de.slyrex.frosch.ui.TextField;
import de.slyrex.frosch.ui.Ui;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

/** Changes one look: its name and picture, what it brings along and which packs it turns on. */
final class LookEditor {
    private static final Item[] PART_ITEMS = {Items.PAINTING, Items.END_CRYSTAL, Items.GOLDEN_HELMET, Items.TOTEM_OF_UNDYING, Items.TARGET, Items.CLOCK, Items.DYE.pick(DyeColor.LIME)};
    private static final String[] PICTURES = {"painting", "end_crystal", "netherite_sword", "totem_of_undying", "golden_apple", "ender_pearl", "shield",
            "elytra", "nether_star", "amethyst_shard", "sunflower", "grass_block"};
    private static final ItemStack[] STACKS = new ItemStack[PART_ITEMS.length];
    private final Look look;
    private final Runnable close;
    private final TextField name;
    private final Scroll list = new Scroll();
    /** Every pack that can be in the look, the ones that are in it first. The order stays while the page is open. */
    private final List<String> packs = new ArrayList<>();

    LookEditor(Look look, Runnable close) {
        this.look = look;
        this.close = close;
        name = new TextField("Name of the look", 24, t -> look.name = t.trim()).set(look.name).enter(() -> Ui.focus(null));
        if (look.packs != null) for (int i = look.packs.size() - 1; i >= 0; i--) packs.add(look.packs.get(i));
        for (String id : Minecraft.getInstance().getResourcePackRepository().getAvailableIds()) {
            if (id.startsWith("file/") && !id.equals(TextureMixer.MIX_ID)) put(MyLooks.entry(id.substring(5)));
        }
        for (StarterPacks.Pack p : StarterPacks.PACKS) put(MyLooks.entry(p));
    }

    private void put(String entry) {
        if (!packs.contains(entry)) packs.add(entry);
    }

    void render(int x1, int y, int x2, int bottom) {
        Ui.iconButton(x1 - 2, y, 18, Icon.BACK, "Done", close);
        name.draw(x1 + 20, y, Math.min(190, (x2 - x1) / 2f - 24));
        int bx = x2 - 86;
        Ui.primary(bx, y, 86, 18, "Use this look", () -> {
            MyLooks.use(look);
            close.run();
        });
        Ui.button(bx - 60, y, 56, 18, "Done", close);
        y += 26;
        int half = (x2 - x1 - 10) / 2, rx = x1 + half + 10;
        parts(x1, y, half, bottom);
        packs(rx, y, x2 - rx, bottom);
    }

    // ---------- what is in it ----------

    private void parts(int x, int y, int w, int bottom) {
        y = Ui.section(x, y, w, "What this look changes");
        int n = Part.values().length, h = Math.max(24, Math.min(34, (bottom - y - 44) / n - 4));
        for (Part p : Part.values()) {
            boolean in = MyLooks.has(look, p);
            Ui.surface(Anim.id("lookPart" + p), x, y, x + w, y + h, 7, false);
            int i = p.ordinal();
            if (STACKS[i] == null) STACKS[i] = Icons.of(PART_ITEMS[i]);
            float old = Gfx.fade(in ? 1 : 0.4f), mid = y + h / 2f;
            Gfx.item(STACKS[i], x + 8, mid - 8, 16);
            Gfx.unfade(old);
            float room = w - 32 - (in ? 58 : 38);
            Gfx.bold(Gfx.clipBold(p.title, room), x + 31, mid - 9, in ? Gfx.TEXT : Gfx.MUTED);
            String about = MyLooks.about(look, p);
            Gfx.small(Gfx.clipSmall(about, room), x + 31, mid + 2, Gfx.MUTED);
            if (Gfx.smallWidth(about) > room) Ui.tip(x, y, x + w, y + h, about);
            Ui.switchAt(Anim.id("lookPartSwitch" + p), x + w - 30, mid - 6, in);
            Ui.hit(x, y, x + w, y + h, () -> {
                if (in) MyLooks.drop(look, p);
                else MyLooks.take(look, p);
                FroschConfig.save();
            });
            if (in) Ui.iconButton(x + w - 51, mid - 9, 18, Icon.REFRESH, "Take what you have right now", () -> {
                MyLooks.take(look, p);
                FroschConfig.save();
                Ui.note("Saved");
            });
            y += h + 4;
        }
        pictures(x, y + 3, w);
    }

    private void pictures(int x, int y, int w) {
        Gfx.small("Picture", x + 1, y + 7, Gfx.MUTED);
        float px = x + 34, size = Math.min(21, (w - 34) / (float) PICTURES.length);
        for (String p : PICTURES) {
            String id = "minecraft:" + p;
            Look sample = new Look();
            sample.icon = id;
            Ui.tile("lookPicture" + p, px, y, size - 2, MyLooks.icon(sample), look.icon.equals(id), () -> {
                look.icon = id;
                FroschConfig.save();
            });
            px += size;
        }
    }

    // ---------- packs ----------

    private void packs(int x, int y, int w, int bottom) {
        y = Ui.section(x, y, w, "Texture packs");
        if (look.packs == null) {
            Ui.empty(x, y, w, Icon.IMAGE, "This look leaves your packs alone");
            return;
        }
        y = Ui.toggle(x, y, w, "My other packs stay on", "Packs that are not in this look are not turned off", look.keepOthers, on -> look.keepOthers = on);
        int start = list.begin(x - 3, y, x + w + 3, bottom), ly = start + 1, h = 24;
        for (String e : packs) {
            if (Ui.visible(ly, ly + h)) pack(e, x, ly, w - 4, h);
            ly += h + 3;
        }
        list.end(start, ly);
    }

    private void pack(String entry, int x, int y, int w, int h) {
        StarterPacks.Pack p = MyLooks.starter(entry);
        boolean in = look.packs.contains(entry), there = p == null || StarterPacks.installed(p);
        Ui.surface(Anim.id("lookPack" + entry), x, y, x + w, y + h, 6, false);
        LookCards.pack(entry, x + 6, y + 4, 16);
        String title = p != null ? p.title() : entry.toLowerCase(java.util.Locale.ROOT).endsWith(".zip") ? entry.substring(0, entry.length() - 4) : entry;
        float room = w - 64 - (there ? 0 : 46);
        Gfx.text(Gfx.clip(title, room), x + 29, y + 8, in ? Gfx.TEXT : Gfx.MUTED);
        if (!there) {
            Icon.DOWNLOAD.draw(x + w - 40, y + h / 2f, 9, Gfx.DIM);
            Ui.tip(x, y, x + w, y + h, "Is downloaded from Modrinth when you use the look");
        }
        Ui.switchAt(Anim.id("lookPackSwitch" + entry), x + w - 29, y + 6, in);
        Ui.hit(x, y, x + w, y + h, () -> {
            // the pack that was turned on last lies on top
            if (!look.packs.remove(entry)) look.packs.add(entry);
            FroschConfig.save();
        });
    }
}
