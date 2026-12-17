package de.ringsmp.frosch.feature;

import de.ringsmp.frosch.ui.Icons;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import de.ringsmp.frosch.FroschClient;
import de.ringsmp.frosch.ui.Toasts;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Search resource packs on Modrinth and download them into the resourcepacks folder.
 * Packs are only downloaded when you click. Packs that break the RingSmp rules
 * (x-ray, fullbright, health displays) are filtered out.
 */
public final class PackBrowser {
    private static final String[] BLOCKED = {"xray", "x-ray", "x ray", "ore finder", "orefinder", "see through", "cheat",
            "hack", "ore highlight", "ore outline", "glowing ores", "glowing ore", "ore glow", "visible ores", "cave finder",
            "fullbright", "full bright", "night vision", "health indicator", "health bar", "health display", "hp bar",
            "show health", "mob health"};

    public static final class Hit {
        public final String id, slug, title, description, author;
        public final long downloads;
        public final String iconUrl;
        public volatile Identifier icon;
        public volatile String state = "";
        public volatile double progress = -1;
        public volatile String file;

        Hit(String id, String slug, String title, String description, String author, long downloads, String iconUrl) {
            this.id = id;
            this.slug = slug;
            this.title = title;
            this.description = description;
            this.author = author;
            this.downloads = downloads;
            this.iconUrl = iconUrl;
        }

        public boolean busy() {
            return state.startsWith("Downloading") || state.startsWith("Checking");
        }
    }

    public static final List<Hit> RESULTS = new CopyOnWriteArrayList<>();
    public static volatile String status = "";
    public static volatile boolean loading;
    private static volatile int searchId;

    private PackBrowser() {
    }

    public static boolean blocked(String text) {
        String l = text.toLowerCase(Locale.ROOT);
        for (String b : BLOCKED) if (l.contains(b)) return true;
        return false;
    }

    public static void search(String query, boolean pvpOnly) {
        int id = ++searchId;
        loading = true;
        status = "Searching Modrinth …";
        String q = query == null ? "" : query.trim();
        if (q.isEmpty() && pvpOnly) q = "pvp";
        String facets = "[[\"project_type:resourcepack\"],[\"versions:" + Modrinth.GAME_VERSION + "\"]]";
        String url = Modrinth.API + "/search?limit=40&index=" + (q.isEmpty() ? "downloads" : "relevance")
                + "&query=" + Modrinth.enc(q) + "&facets=" + Modrinth.enc(facets);
        Modrinth.HTTP.sendAsync(Modrinth.request(url, Duration.ofSeconds(15)).GET().build(), HttpResponse.BodyHandlers.ofString())
                .thenAccept(res -> {
                    if (id != searchId) return;
                    if (res.statusCode() != 200) {
                        status = "Modrinth error " + res.statusCode();
                        loading = false;
                        return;
                    }
                    List<Hit> list = new ArrayList<>();
                    int hidden = 0;
                    JsonArray hits = JsonParser.parseString(res.body()).getAsJsonObject().getAsJsonArray("hits");
                    for (JsonElement e : hits) {
                        JsonObject o = e.getAsJsonObject();
                        String title = Modrinth.str(o, "title"), desc = Modrinth.str(o, "description");
                        if (blocked(title + " " + desc + " " + Modrinth.str(o, "slug"))) {
                            hidden++;
                            continue;
                        }
                        list.add(new Hit(Modrinth.str(o, "project_id"), Modrinth.str(o, "slug"), title, desc, Modrinth.str(o, "author"),
                                o.has("downloads") ? o.get("downloads").getAsLong() : 0, Modrinth.str(o, "icon_url")));
                    }
                    RESULTS.clear();
                    RESULTS.addAll(list);
                    status = list.size() + " packs" + (hidden > 0 ? " · " + hidden + " hidden (not allowed on RingSmp)" : "");
                    loading = false;
                    for (Hit h : list) {
                        Identifier tid = FroschClient.id("pack_icon/" + h.id.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_]", "_"));
                        Modrinth.loadIcon(h.iconUrl, tid, done -> h.icon = done);
                    }
                }).exceptionally(t -> {
                    status = "No connection to Modrinth";
                    loading = false;
                    return null;
                });
    }

    public static void download(Hit h) {
        if (h.busy()) return;
        h.state = "Checking …";
        h.progress = -1;
        CompletableFuture.runAsync(() -> {
            try {
                Modrinth.FileInfo f = Modrinth.bestFile(h.id);
                if (f == null) {
                    h.state = "No file found";
                    return;
                }
                if (f.size() > Modrinth.MAX_BYTES) {
                    h.state = "Too big";
                    return;
                }
                Path dir = Minecraft.getInstance().getResourcePackDirectory();
                Files.createDirectories(dir);
                String name = Modrinth.safeName(f.filename());
                if (!name.toLowerCase(Locale.ROOT).endsWith(".zip")) name += ".zip";
                h.state = "Downloading …";
                h.progress = 0;
                Modrinth.download(f, dir.resolve(name), v -> h.progress = v);
                h.file = name;
                h.state = "Installed";
                h.progress = -1;
                Minecraft.getInstance().execute(TextureMixer::scanAsync);
                Toasts.show("Pack installed", h.title, Icons.of(Items.PAINTING));
            } catch (Exception e) {
                h.state = "Failed";
                h.progress = -1;
                FroschClient.LOG.warn("Pack download failed: {} ({})", h.title, e.toString());
            }
        });
    }
}
