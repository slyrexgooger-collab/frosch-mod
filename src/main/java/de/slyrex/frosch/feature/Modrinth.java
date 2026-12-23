package de.slyrex.frosch.feature;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.HexFormat;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;

/** Tiny Modrinth client: versions, downloads with checksum, PNG icons. Never call it on the render thread. */
public final class Modrinth {
    public static final String API = "https://api.modrinth.com/v2";
    public static final String GAME_VERSION = SharedConstants.getCurrentVersion().id();
    public static final long MAX_BYTES = 300L * 1024 * 1024;
    private static final String USER_AGENT = "FroschMod/2.0 (Minecraft mod)";
    static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(8)).followRedirects(HttpClient.Redirect.NORMAL).build();

    public record FileInfo(String url, String filename, long size, String sha1, String version) {
    }

    private Modrinth() {
    }

    static HttpRequest.Builder request(String url, Duration timeout) {
        return HttpRequest.newBuilder(URI.create(url)).timeout(timeout).header("User-Agent", USER_AGENT);
    }

    public static JsonElement getJson(String url) throws IOException, InterruptedException {
        HttpResponse<String> r = HTTP.send(request(url, Duration.ofSeconds(15)).GET().build(), HttpResponse.BodyHandlers.ofString());
        if (r.statusCode() != 200) throw new IOException("Modrinth answered " + r.statusCode());
        return JsonParser.parseString(r.body());
    }

    /** The newest .zip made for this Minecraft version, otherwise the newest .zip at all. */
    public static FileInfo bestFile(String projectId) throws IOException, InterruptedException {
        String gv = URLEncoder.encode("[\"" + GAME_VERSION + "\"]", StandardCharsets.UTF_8);
        FileInfo f = pick(getJson(API + "/project/" + projectId + "/version?game_versions=" + gv).getAsJsonArray());
        if (f == null) f = pick(getJson(API + "/project/" + projectId + "/version").getAsJsonArray());
        return f;
    }

    private static FileInfo pick(JsonArray versions) {
        for (JsonElement v : versions) {
            JsonObject vo = v.getAsJsonObject();
            JsonObject best = null;
            for (JsonElement f : vo.getAsJsonArray("files")) {
                JsonObject fo = f.getAsJsonObject();
                if (!str(fo, "filename").toLowerCase(Locale.ROOT).endsWith(".zip")) continue;
                if (best == null || (fo.has("primary") && fo.get("primary").getAsBoolean())) best = fo;
            }
            if (best != null) {
                String sha1 = best.has("hashes") && best.getAsJsonObject("hashes").has("sha1")
                        ? best.getAsJsonObject("hashes").get("sha1").getAsString() : "";
                long size = best.has("size") ? best.get("size").getAsLong() : -1;
                return new FileInfo(str(best, "url"), str(best, "filename"), size, sha1, str(vo, "version_number"));
            }
        }
        return null;
    }

    /** Downloads into target (through a .part file) and checks size and SHA-1. */
    public static void download(FileInfo f, Path target, DoubleConsumer progress) throws IOException, InterruptedException {
        if (f.size() > MAX_BYTES) throw new IOException("file too big");
        if (!f.url().startsWith("https://")) throw new IOException("unsafe download address");
        Path tmp = target.resolveSibling(target.getFileName() + ".part");
        HttpResponse<InputStream> r = HTTP.send(request(f.url(), Duration.ofMinutes(5)).GET().build(),
                HttpResponse.BodyHandlers.ofInputStream());
        if (r.statusCode() != 200) {
            r.body().close();
            throw new IOException("download answered " + r.statusCode());
        }
        MessageDigest md;
        try {
            md = MessageDigest.getInstance("SHA-1");
        } catch (Exception e) {
            throw new IOException(e);
        }
        long done = 0;
        try (InputStream in = r.body(); OutputStream out = Files.newOutputStream(tmp)) {
            byte[] buf = new byte[64 * 1024];
            int n;
            while ((n = in.read(buf)) > 0) {
                out.write(buf, 0, n);
                md.update(buf, 0, n);
                done += n;
                if (done > MAX_BYTES) throw new IOException("file too big");
                if (f.size() > 0) progress.accept(Math.min(1.0, done / (double) f.size()));
            }
        } catch (IOException | RuntimeException e) {
            Files.deleteIfExists(tmp);
            throw e;
        }
        if (!f.sha1().isEmpty() && !HexFormat.of().formatHex(md.digest()).equalsIgnoreCase(f.sha1())) {
            Files.deleteIfExists(tmp);
            throw new IOException("checksum does not match");
        }
        Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING);
    }

    public static String sha1(Path file) throws IOException {
        try (InputStream in = Files.newInputStream(file)) {
            MessageDigest md = MessageDigest.getInstance("SHA-1");
            byte[] buf = new byte[64 * 1024];
            int n;
            while ((n = in.read(buf)) > 0) md.update(buf, 0, n);
            return HexFormat.of().formatHex(md.digest());
        } catch (java.security.NoSuchAlgorithmException e) {
            throw new IOException(e);
        }
    }

    /** A file name without characters Windows does not allow (and without § color codes). */
    public static String safeName(String name) {
        String s = name.replaceAll("§.", "").replaceAll("[\\\\/:*?\"<>|§]", "").replaceAll("\\s+", " ").trim();
        return s.isEmpty() ? "pack" : s;
    }

    /** Pack pictures are often 512 pixels wide and more, but the menu shows them small. */
    private static NativeImage shrink(NativeImage img) {
        int size = 96, w = img.getWidth(), h = img.getHeight();
        if (w <= size && h <= size) return img;
        float k = size / (float) Math.max(w, h);
        NativeImage out = new NativeImage(Math.max(1, Math.round(w * k)), Math.max(1, Math.round(h * k)), false);
        img.resizeSubRectTo(0, 0, w, h, out);
        img.close();
        return out;
    }

    /** Registers PNG bytes as a GUI texture (on the main thread) and hands back the id. */
    public static void registerPng(byte[] png, Identifier id, Consumer<Identifier> done) {
        if (png == null || png.length < 8 || (png[0] & 0xFF) != 0x89 || png[1] != 'P') return;
        try {
            NativeImage img = shrink(NativeImage.read(png));
            Minecraft.getInstance().execute(() -> {
                Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(() -> "frosch-icon", img));
                done.accept(id);
            });
        } catch (Exception ignored) {
            // broken image
        }
    }

    public static void loadIcon(String url, Identifier id, Consumer<Identifier> done) {
        if (url == null || url.isEmpty()) return;
        HTTP.sendAsync(request(url, Duration.ofSeconds(10)).GET().build(), HttpResponse.BodyHandlers.ofByteArray())
                .thenAccept(res -> {
                    if (res.statusCode() == 200) registerPng(res.body(), id, done);
                }).exceptionally(t -> null);
    }

    static String str(JsonObject o, String key) {
        return o.has(key) && !o.get(key).isJsonNull() ? o.get(key).getAsString() : "";
    }

    static String enc(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }
}
