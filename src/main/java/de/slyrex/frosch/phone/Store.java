package de.slyrex.frosch.phone;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import de.slyrex.frosch.FroschClient;
import de.slyrex.frosch.feature.FroschServer;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.util.Util;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** What the phone remembers on this computer: names, chats, calls and notes. Every account has its own folder. */
final class Store {
    static final class Data {
        /** Account id -> the last name that was seen. */
        Map<String, String> names = new LinkedHashMap<>();
        Map<String, Chats.Chat> chats = new LinkedHashMap<>();
        List<Calls.Past> calls = new ArrayList<>();
        List<String> favorites = new ArrayList<>();
        List<Note> notes = new ArrayList<>();
        /** Games against the buddy: "kind" -> wins, losses, draws. */
        Map<String, int[]> buddy = new LinkedHashMap<>();
        List<Alarm> alarms = new ArrayList<>();
        /** Games against the buddy that are not over, by their kind. */
        Map<String, Matches.Saved> matches = new LinkedHashMap<>();
        /** The own ships in games against friends: id of the game -> fleet and salt. */
        Map<String, String> fleets = new LinkedHashMap<>();
        /** Best results that the server already knows. */
        Map<String, Integer> sent = new LinkedHashMap<>();
    }

    static final class Note {
        String text = "";
        long at;
    }

    static final class Alarm {
        /** Minutes after midnight on the clock of the computer. */
        int minute;
        boolean on = true;
        String name = "";
    }

    private static final Gson GSON = new GsonBuilder().disableHtmlEscaping().create();

    private static Data data;
    private static boolean dirty;
    private static long saved;

    private Store() {
    }

    static Path folder() {
        return FabricLoader.getInstance().getConfigDir().resolve("frosch-phone").resolve(FroschServer.myUuid());
    }

    static Data get() {
        if (data == null) data = load();
        return data;
    }

    private static Data load() {
        Path file = folder().resolve("phone.json");
        Data d = null;
        if (Files.exists(file)) {
            try {
                d = GSON.fromJson(Files.readString(file, StandardCharsets.UTF_8), Data.class);
            } catch (IOException | JsonParseException e) {
                FroschClient.LOG.warn("The file of the Frog-Phone cannot be read: {}", e.toString());
                try {
                    // never lose the messages because of one broken letter
                    Files.move(file, file.resolveSibling("phone-broken.json"), StandardCopyOption.REPLACE_EXISTING);
                } catch (IOException ignored) {
                    // then it is written again
                }
            }
        }
        if (d == null) d = new Data();
        // nothing in the file is trusted: somebody may have changed it by hand
        if (d.names == null) d.names = new LinkedHashMap<>();
        if (d.chats == null) d.chats = new LinkedHashMap<>();
        d.chats.values().removeIf(c -> c == null || c.id == null);
        d.chats.values().forEach(Chats.Chat::repair);
        d.calls = whole(d.calls);
        d.favorites = whole(d.favorites);
        d.notes = whole(d.notes);
        for (Note n : d.notes) if (n.text == null) n.text = "";
        d.alarms = whole(d.alarms);
        for (Alarm a : d.alarms) if (a.name == null) a.name = "";
        if (d.buddy == null) d.buddy = new LinkedHashMap<>();
        d.buddy.values().removeIf(a -> a == null || a.length != 3);
        if (d.sent == null) d.sent = new LinkedHashMap<>();
        if (d.matches == null) d.matches = new LinkedHashMap<>();
        d.matches.values().removeIf(m -> m == null || m.moves == null);
        if (d.fleets == null) d.fleets = new LinkedHashMap<>();
        d.fleets.values().removeIf(f -> f == null || f.length() != 31);
        return d;
    }

    private static <T> List<T> whole(List<T> list) {
        List<T> out = list == null ? new ArrayList<>() : new ArrayList<>(list);
        out.removeIf(Objects::isNull);
        return out;
    }

    /** Something changed: it is written a little later, together with everything else. */
    static void save() {
        dirty = true;
    }

    static void tick() {
        if (dirty && System.currentTimeMillis() - saved > 3000) write(false);
    }

    /** Writes the file. At the end of the game this waits until it is done. */
    static void write(boolean now) {
        if (!dirty || data == null) return;
        dirty = false;
        saved = System.currentTimeMillis();
        String json = GSON.toJson(data);
        Path file = folder().resolve("phone.json");
        Runnable work = () -> put(file, json.getBytes(StandardCharsets.UTF_8));
        if (now) work.run();
        else Util.ioPool().execute(work);
    }

    /** Writes under another name first, so there is never half a file. */
    static synchronized void put(Path file, byte[] bytes) {
        try {
            Files.createDirectories(file.getParent());
            Path fresh = file.resolveSibling(file.getFileName() + ".new");
            Files.write(fresh, bytes);
            Files.move(fresh, file, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            FroschClient.LOG.warn("The Frog-Phone could not save {}: {}", file.getFileName(), e.toString());
        }
    }

    /** Deletes everything the phone knows on this computer. */
    static void wipe() {
        data = new Data();
        dirty = true;
        Path pictures = folder().resolve("pictures");
        Util.ioPool().execute(() -> {
            try (var files = Files.newDirectoryStream(pictures, "*.jpg")) {
                for (Path p : files) Files.deleteIfExists(p);
            } catch (IOException e) {
                // there were none
            }
        });
    }
}
