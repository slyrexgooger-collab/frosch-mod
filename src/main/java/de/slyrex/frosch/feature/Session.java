package de.slyrex.frosch.feature;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.multiplayer.ServerData;

/** What is known about the world the player is in right now. */
public final class Session {
    private static long joined;

    private Session() {
    }

    /** Called every tick. */
    public static void tick(Minecraft mc) {
        if (mc.getConnection() == null) joined = 0;
        else if (joined == 0) joined = System.currentTimeMillis();
    }

    /** Time since joining, e.g. "1:05 h" or "12 min". */
    public static String time() {
        if (joined == 0) return "0 min";
        long min = (System.currentTimeMillis() - joined) / 60_000;
        return min < 60 ? min + " min" : String.format("%d:%02d h", min / 60, min % 60);
    }

    /** Own ping in milliseconds, or -1. */
    public static int ping() {
        Minecraft mc = Minecraft.getInstance();
        ClientPacketListener net = mc.getConnection();
        PlayerInfo me = net == null || mc.player == null ? null : net.getPlayerInfo(mc.player.getUUID());
        return me == null ? -1 : me.getLatency();
    }

    /** Server address or world name; empty in the main menu. */
    public static String world() {
        Minecraft mc = Minecraft.getInstance();
        ServerData server = mc.getCurrentServer();
        if (server != null) return server.ip.toLowerCase(java.util.Locale.ROOT);
        return mc.getSingleplayerServer() == null ? "" : mc.getSingleplayerServer().getWorldData().getLevelName();
    }

    /** "overworld", "the_nether" or "the_end". */
    public static String dimension() {
        Minecraft mc = Minecraft.getInstance();
        return mc.level == null ? "overworld" : mc.level.dimension().identifier().getPath();
    }
}
