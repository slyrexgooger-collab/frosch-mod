package de.slyrex.frosch.ui.pages.builder;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.config.BuilderSettings;
import de.slyrex.frosch.feature.BlockTones;
import de.slyrex.frosch.feature.Places;
import de.slyrex.frosch.feature.Session;
import de.slyrex.frosch.feature.Shopping;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.TextField;
import de.slyrex.frosch.ui.Ui;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;

/** Where the other portal has to stand, and how much obsidian a frame needs. */
final class PortalTab extends Part {
    private static final int BORDER = 30_000_000;
    private static final String[] WORLDS = {"Overworld", "Nether"}, NAMES = {"X", "Y", "Z"};
    /** Minecraft's moving picture of a portal: 32 pictures below each other. */
    private static final Identifier SWIRL = Identifier.withDefaultNamespace("textures/block/nether_portal.png");
    private static final int FRAMES = 32;

    private final TextField[] fields = new TextField[3];

    PortalTab() {
        for (int i = 0; i < 3; i++) fields[i] = new TextField(NAMES[i], 9, t -> read()).only(c -> c == '-' || c >= '0' && c <= '9');
        show();
    }

    private void show() {
        BuilderSettings c = settings();
        fields[0].set(String.valueOf(c.x));
        fields[1].set(String.valueOf(c.y));
        fields[2].set(String.valueOf(c.z));
    }

    private void read() {
        BuilderSettings c = settings();
        c.x = number(fields[0]);
        c.y = number(fields[1]);
        c.z = number(fields[2]);
        FroschConfig.save();
    }

    private static int number(TextField f) {
        try {
            return Math.clamp(Long.parseLong(f.trimmed()), -BORDER, BORDER);
        } catch (NumberFormatException e) {
            // empty, or only a minus so far
            return 0;
        }
    }

    private void here() {
        var player = Minecraft.getInstance().player;
        if (player == null || Session.dimension().equals("the_end")) {
            Ui.note(player == null ? "Join a world first" : "There are no such portals in the End");
            return;
        }
        BuilderSettings c = settings();
        BlockPos at = player.blockPosition();
        c.x = at.getX();
        c.y = at.getY();
        c.z = at.getZ();
        c.nether = Session.dimension().equals("the_nether");
        show();
        FroschConfig.save();
    }

    @Override
    public int draw(int x, int y, int w, int h) {
        BuilderSettings c = settings();
        int half = (w - 12) / 2, right = x + half + 12, ly = Ui.section(x, y, half, "Your portal");
        ly = Ui.choice(x, ly, half, "It stands in", WORLDS, c.nether ? 1 : 0, v -> c.nether = v == 1);
        float fw = (half - 8) / 3f;
        for (int i = 0; i < 3; i++) {
            float fx = x + i * (fw + 4);
            Gfx.small(NAMES[i], fx + 2, ly + 1, Gfx.MUTED);
            fields[i].draw(fx, ly + 11, fw);
        }
        Ui.button(x, ly + 35, half, 20, Icon.PLACE, "Use my position", this::here);
        ly += 59;
        int ry = other(right, Ui.section(right, y, half, "The other portal"), half, c);
        return frame(x, Math.max(ly, ry) + 8, w, half, c);
    }

    private static int other(int x, int y, int w, BuilderSettings c) {
        int ox = c.nether ? c.x * 8 : Math.floorDiv(c.x, 8), oz = c.nether ? c.z * 8 : Math.floorDiv(c.z, 8);
        String place = ox + "  " + c.y + "  " + oz, world = c.nether ? "overworld" : "the_nether";
        Ui.card(x, y, x + w, y + 55);
        Gfx.small("Build it in the " + WORLDS[c.nether ? 0 : 1] + " at", x + 10, y + 8, Gfx.MUTED);
        Gfx.text(true, 14, Gfx.clip(place, w - 20, true, 14), x + 10, y + 19, Gfx.ACCENT);
        double far = Math.hypot(c.nether ? ox : c.x, c.nether ? oz : c.z);
        Gfx.small(Gfx.clipSmall("From 0 0 it is " + Places.meters(far) + ", through the Nether only " + Places.meters(far / 8), w - 20), x + 10, y + 40, Gfx.MUTED);
        int bw = (w - 4) / 2;
        Ui.button(x, y + 59, bw, 20, Icon.COPY, "Copy", () -> Ui.copy(ox + " " + c.y + " " + oz));
        Ui.button(x + bw + 4, y + 59, w - bw - 4, 20, Icon.STAR, "Save as a place", () -> {
            FroschConfig.Place p = new FroschConfig.Place();
            p.name = "Portal";
            p.x = ox;
            p.y = c.y;
            p.z = oz;
            p.world = Session.world();
            p.dimension = world;
            p.time = System.currentTimeMillis();
            FroschConfig.get().places.add(p);
            FroschConfig.save();
            Ui.note("Saved under Places");
        });
        return Gfx.wrapSmall("A portal leads to the nearest one around this place: within 16 blocks in the Nether, 128 in the Overworld. "
                + "If there is none, the game builds a new one. Build yours exactly here, then both lead to each other.", x + 1, y + 86, w - 4, Gfx.DIM);
    }

    private static int frame(int x, int y, int w, int half, BuilderSettings c) {
        y = Ui.section(x, y, w, "Portal frame");
        int across = Math.clamp(c.portalWidth, 2, 21), up = Math.clamp(c.portalHeight, 3, 21), need = 2 * (across + up), ly = y;
        ly = Ui.stepper(x, ly, half, "Blocks inside across", across, 2, 21, v -> {
            c.portalWidth = v;
            FroschConfig.save();
        });
        ly = Ui.stepper(x, ly, half, "Blocks inside up", up, 3, 21, v -> {
            c.portalHeight = v;
            FroschConfig.save();
        });
        Gfx.text(true, 12, need + " obsidian", x + 1, ly + 4, Gfx.TEXT);
        Gfx.small(need + 4 + " with the corners, which are not needed", x + 1, ly + 19, Gfx.MUTED);
        Ui.button(x, ly + 32, 110, 20, Icon.PLUS, "Shopping list", () -> {
            Shopping.add("minecraft:obsidian", need);
            Ui.note("Added");
        });
        int room = 100;
        float pixel = Gfx.pixel(), cell = (float) Math.floor(Math.min(room / (up + 2f), (w - half - 24) / (across + 2f)) / pixel) * pixel;
        float left = Gfx.snap(x + half + 12 + (w - half - 12 - cell * (across + 2)) / 2), top = y;
        float frame = (int) (Anim.time() * 12) % FRAMES / (float) FRAMES;
        BlockTones.Tone stone = BlockTones.ready() ? BlockTones.of("minecraft:obsidian") : null;
        for (int row = 0; row < up + 2; row++) {
            for (int col = 0; col < across + 2; col++) {
                boolean side = col == 0 || col == across + 1, edge = row == 0 || row == up + 1;
                float cx = left + col * cell, cy = top + row * cell;
                // the corners are only hinted at
                float old = Gfx.fade(side && edge ? 0.35f : 1);
                if (side || edge) {
                    if (stone == null) Gfx.fill(cx, cy, cx + cell, cy + cell, Gfx.CARD_HOVER);
                    else Faces.draw(stone, cx, cy, cx + cell, cy + cell);
                }
                Gfx.unfade(old);
            }
            // the picture repeats itself sideways, so a row needs only one piece
            if (row > 0 && row <= up) Gfx.picture(SWIRL, left + cell, top + row * cell, left + (across + 1) * cell, top + (row + 1) * cell, 0, frame, across, frame + 1f / FRAMES, 0xDDFFFFFF);
        }
        return (int) Math.max(ly + 56, top + cell * (up + 2) + 4);
    }
}
