package de.ringsmp.frosch.feature;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.platform.NativeImage;
import de.ringsmp.frosch.FroschClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

import java.io.InputStream;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Browse resource packs on Modrinth and download them into your resourcepacks folder.
 * Packs are only downloaded when you click "Download". X-ray style packs are filtered out
 * because they break the RingSmp rules.
 */
public final class PackBrowser {
    private static final String API = "https://api.modrinth.com/v2";
    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(8)).followRedirects(HttpClient.Redirect.NORMAL).build();
    private static final String[] BLOCKED = {"xray", "x-ray", "x ray", "ore finder", "orefinder", "see through", "cheat",
            "hack", "ore highlight", "ore outline", "glowing ores", "visible ores", "cave finder", "fullbright ores"};
    private static final long MAX_BYTES = 300L * 1024 * 1024;

    public static final class Hit {
        public final String id, title, description, author;
        public final long downloads;
        public final String iconUrl;
        public volatile Identifier icon;
        public volatile String state = "";

        Hit(String id, String title, String description, String author, long downloads, String iconUrl) {
            this.id = id;
            this.title = title;
            this.description = description;
            this.author = author;
            this.downloads = downloads;
            this.iconUrl = iconUrl;
        }
    }

    public static final List<Hit> RESULTS = new CopyOnWriteArrayList<>();
    public static volatile String status = "";
    public static volatile boolean loading;
    private static int searchId;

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
        String q = (query == null ? "" : query.trim());
        if (q.isEmpty() && pvpOnly) q = "pvp";
        String facets = "[[\"project_type:resourcepack\"]]";
        String url = API + "/search?limit=40&index=" + (q.isEmpty() ? "downloads" : "relevance")
                + "&query=" + enc(q) + "&facets=" + enc(facets);
        HttpRequest req = HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(15))
                .header("User-Agent", "FroschMod/1.1 (Minecraft mod)").GET().build();
        HTTP.sendAsync(req, HttpResponse.BodyHandlers.ofString()).thenAccept(res -> {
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
                String title = str(o, "title"), desc = str(o, "description");
                if (blocked(title + " " + desc + " " + str(o, "slug"))) {
                    hidden++;
                    continue;
                }
                list.add(new Hit(str(o, "project_id"), title, desc, str(o, "author"),
                        o.has("downloads") ? o.get("downloads").getAsLong() : 0, str(o, "icon_url")));
            }
            RESULTS.clear();
            RESULTS.addAll(list);
            status = list.size() + " packs" + (hidden > 0 ? " · " + hidden + " x-ray packs hidden (not allowed)" : "");
            loading = false;
            for (Hit h : list) loadIcon(h);
        }).exceptionally(t -> {
            status = "No connection to Modrinth";
            loading = false;
            return null;
        });
    }

    private static void loadIcon(Hit h) {
        if (h.iconUrl == null || h.iconUrl.isEmpty()) return;
        HttpRequest req = HttpRequest.newBuilder(URI.create(h.iconUrl)).timeout(Duration.ofSeconds(10))
                .header("User-Agent", "FroschMod/1.1 (Minecraft mod)").GET().build();
        HTTP.sendAsync(req, HttpResponse.BodyHandlers.ofByteArray()).thenAccept(res -> {
            byte[] b = res.body();
            // only PNG can be read by Minecraft (webp/gif icons are skipped)
            if (res.statusCode() != 200 || b.length < 8 || (b[0] & 0xFF) != 0x89 || b[1] != 'P') return;
            try {
                NativeImage img = NativeImage.read(b);
                Identifier tid = FroschClient.id("pack_icon/" + h.id.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_]", "_"));
                Minecraft.getInstance().execute(() -> {
                    Minecraft.getInstance().getTextureManager().register(tid, new DynamicTexture(() -> "frosch-pack-icon", img));
                    h.icon = tid;
                });
            } catch (Exception ignored) {
                // broken icon
            }
        }).exceptionally(t -> null);
    }

    public static void download(Hit h) {
        if (h.state.startsWith("Downloading")) return;
        h.state = "Downloading …";
        HttpRequest req = HttpRequest.newBuilder(URI.create(API + "/project/" + h.id + "/version"))
                .timeout(Duration.ofSeconds(15)).header("User-Agent", "FroschMod/1.1 (Minecraft mod)").GET().build();
        HTTP.sendAsync(req, HttpResponse.BodyHandlers.ofString()).thenAccept(res -> {
            try {
                JsonArray versions = JsonParser.parseString(res.body()).getAsJsonArray();
                JsonObject file = null;
                for (JsonElement v : versions) {
                    JsonArray files = v.getAsJsonObject().getAsJsonArray("files");
                    for (JsonElement f : files) {
                        JsonObject fo = f.getAsJsonObject();
                        if (!str(fo, "filename").toLowerCase(Locale.ROOT).endsWith(".zip")) continue;
                        if (file == null || (fo.has("primary") && fo.get("primary").getAsBoolean())) file = fo;
                    }
                    if (file != null) break;
                }
                if (file == null) {
                    h.state = "No file found";
                    return;
                }
                if (file.has("size") && file.get("size").getAsLong() > MAX_BYTES) {
                    h.state = "Too big";
                    return;
                }
                String name = str(file, "filename").replaceAll("[\\\\/:*?\"<>|]", "_");
                Path target = Minecraft.getInstance().getResourcePackDirectory().resolve(name);
                Path tmp = target.resolveSibling(name + ".part");
                HttpRequest dl = HttpRequest.newBuilder(URI.create(str(file, "url"))).timeout(Duration.ofMinutes(5))
                        .header("User-Agent", "FroschMod/1.1 (Minecraft mod)").GET().build();
                HttpResponse<InputStream> r = HTTP.send(dl, HttpResponse.BodyHandlers.ofInputStream());
                try (InputStream in = r.body()) {
                    Files.copy(in, tmp, StandardCopyOption.REPLACE_EXISTING);
                }
                if (Files.size(tmp) > MAX_BYTES) {
                    Files.deleteIfExists(tmp);
                    h.state = "Too big";
                    return;
                }
                Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING);
                h.state = "Installed ✔";
                TextureMixer.scanAsync();
            } catch (Exception e) {
                h.state = "Failed";
                FroschClient.LOG.warn("Pack download failed: {}", h.title, e);
            }
        }).exceptionally(t -> {
            h.state = "Failed";
            return null;
        });
    }

    private static String str(JsonObject o, String key) {
        return o.has(key) && !o.get(key).isJsonNull() ? o.get(key).getAsString() : "";
    }

    private static String enc(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }
}
