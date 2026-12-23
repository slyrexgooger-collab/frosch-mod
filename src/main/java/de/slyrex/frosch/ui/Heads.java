package de.slyrex.frosch.ui;

import de.slyrex.frosch.feature.Reputation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.PlayerFaceExtractor;
import net.minecraft.client.multiplayer.PlayerInfo;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Faces and names of the players in the tab list. */
public final class Heads {
    private Heads() {
    }

    private static PlayerInfo find(String name) {
        var net = Minecraft.getInstance().getConnection();
        if (net == null) return null;
        for (PlayerInfo p : net.getOnlinePlayers()) if (p.getProfile().name().equalsIgnoreCase(name)) return p;
        return null;
    }

    /** The face of a player; somebody who is not online gets their first letter. */
    public static void draw(String name, float x, float y, int size) {
        PlayerInfo info = find(name);
        if (info == null) {
            int c = 0xFF000000 | Gfx.hsv((name.toLowerCase(Locale.ROOT).hashCode() & 1023) / 1023f, 0.45f, 0.55f);
            Gfx.round(x, y, x + size, y + size, size / 5f, c);
            String first = name.isEmpty() ? "?" : name.substring(0, 1).toUpperCase(Locale.ROOT);
            Gfx.centered(true, size * 0.55f, first, x + size / 2f, y + size * 0.5f - size * 0.275f, 0xFFFFFFFF);
            return;
        }
        var g = Gfx.raw();
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        PlayerFaceExtractor.extractRenderState(g, info.getSkin(), 0, 0, size);
        g.pose().popMatrix();
    }

    public static boolean online(String name) {
        return find(name) != null;
    }

    /** Every real name in the tab list. */
    public static List<String> names() {
        var net = Minecraft.getInstance().getConnection();
        List<String> out = new ArrayList<>();
        if (net != null) for (PlayerInfo p : net.getOnlinePlayers()) if (Reputation.validName(p.getProfile().name())) out.add(p.getProfile().name());
        return out;
    }

    /** Names in the tab list that contain a text, without the own name. Names that start with it come first. */
    public static List<String> matching(String text, int max) {
        var mc = Minecraft.getInstance();
        List<String> out = new ArrayList<>();
        if (mc.getConnection() == null) return out;
        String q = text.toLowerCase(Locale.ROOT), me = mc.getUser().getName();
        for (PlayerInfo p : mc.getConnection().getOnlinePlayers()) {
            String n = p.getProfile().name();
            // servers put made-up entries into the tab list for its layout
            if (!n.equalsIgnoreCase(me) && Reputation.validName(n) && n.toLowerCase(Locale.ROOT).contains(q)) out.add(n);
        }
        out.sort((a, b) -> {
            boolean x = a.toLowerCase(Locale.ROOT).startsWith(q), y = b.toLowerCase(Locale.ROOT).startsWith(q);
            return x == y ? a.compareToIgnoreCase(b) : x ? -1 : 1;
        });
        return out.size() > max ? out.subList(0, max) : out;
    }
}
