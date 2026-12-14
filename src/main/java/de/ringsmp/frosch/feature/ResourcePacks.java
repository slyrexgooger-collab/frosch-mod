package de.ringsmp.frosch.feature;

import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.repository.PackRepository;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Turns packs from the resourcepacks folder on and off (main thread only).
 * Single switches are collected and applied together (one reload) when the menu closes.
 */
public final class ResourcePacks {
    private static final Map<String, Boolean> PENDING = new LinkedHashMap<>();

    private ResourcePacks() {
    }

    public static String id(String fileName) {
        return "file/" + fileName;
    }

    public static boolean isOn(String fileName) {
        return fileName != null && Minecraft.getInstance().getResourcePackRepository().getSelectedIds().contains(id(fileName));
    }

    /** On/off including switches that are not applied yet. */
    public static boolean shown(String fileName) {
        Boolean p = fileName == null ? null : PENDING.get(fileName);
        return p != null ? p : isOn(fileName);
    }

    public static void queue(String fileName, boolean on) {
        if (fileName == null) return;
        if (on == isOn(fileName)) PENDING.remove(fileName);
        else PENDING.put(fileName, on);
    }

    public static int pending() {
        return PENDING.size();
    }

    public static void applyPending() {
        if (PENDING.isEmpty()) return;
        List<String> on = new ArrayList<>(), off = new ArrayList<>();
        PENDING.forEach((f, v) -> (v ? on : off).add(f));
        PENDING.clear();
        set(on, off);
    }

    /**
     * Turns the given packs on (in this order, last = on top) and the others off, with one reload.
     * Frosch Mix always stays on top.
     */
    public static void set(List<String> turnOn, Collection<String> turnOff) {
        PENDING.keySet().removeIf(f -> turnOn.contains(f) || turnOff.contains(f));
        Minecraft mc = Minecraft.getInstance();
        PackRepository repo = mc.getResourcePackRepository();
        repo.reload();
        List<String> selected = new ArrayList<>(repo.getSelectedIds());
        for (String f : turnOff) selected.remove(id(f));
        for (String f : turnOn) {
            String id = id(f);
            selected.remove(id);
            if (repo.isAvailable(id)) selected.add(id);
        }
        if (selected.remove(TextureMixer.MIX_ID)) selected.add(TextureMixer.MIX_ID);
        repo.setSelected(selected);
        // reloads the textures only if the list really changed
        mc.options.updateResourcePacks(repo);
    }
}
