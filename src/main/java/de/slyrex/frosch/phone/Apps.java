package de.slyrex.frosch.phone;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/** Every app of the phone, and where the player put them. */
final class Apps {
    record Entry(String id, String title, Supplier<App> maker) {
    }

    static final List<Entry> ALL = List.of(
            new Entry("phone", "Phone", PhoneApp::new), new Entry("messages", "Messages", MessagesApp::new), new Entry("frogtime", "FrogTime", FrogTimeApp::new), new Entry("games", "Games", GamesApp::new),
            new Entry("friends", "Friends", FriendsApp::new), new Entry("camera", "Camera", CameraApp::new), new Entry("photos", "Photos", PhotosApp::new), new Entry("clock", "Clock", ClockApp::new),
            new Entry("weather", "Weather", WeatherApp::new), new Entry("compass", "Compass", CompassApp::new), new Entry("music", "Music", MusicApp::new), new Entry("buddy", "Buddy", BuddyApp::new),
            new Entry("notes", "Notes", NotesApp::new), new Entry("calculator", "Calculator", CalculatorApp::new), new Entry("frosch", "Frosch Mod", MenuApp::new), new Entry("settings", "Settings", SettingsApp::new),
            new Entry("coin", "Coin Flip", CoinApp::new));

    private static final Map<String, App> MADE = new HashMap<>();

    private Apps() {
    }

    private static Entry entry(String id) {
        for (Entry e : ALL) if (e.id.equals(id)) return e;
        return null;
    }

    static App get(String id) {
        return MADE.computeIfAbsent(id, k -> {
            Entry e = entry(k);
            return e == null ? new SettingsApp() : e.maker.get();
        });
    }

    static String title(String id) {
        Entry e = entry(id);
        return e == null ? "" : e.title;
    }

    /** Apps that belong to a secret stay hidden until it is found. */
    private static boolean there(String id) {
        return entry(id) != null && (!id.equals("coin") || Phone.coins());
    }

    /** The row at the bottom. */
    static List<String> dock() {
        List<String> out = new ArrayList<>();
        for (String id : Phone.settings().dock) if (there(id) && !out.contains(id) && out.size() < 4) out.add(id);
        return out;
    }

    /** All others in the order of the player; apps that are new come last. */
    static List<String> home() {
        List<String> dock = dock(), out = new ArrayList<>();
        for (String id : Phone.settings().order) if (there(id) && !dock.contains(id) && !out.contains(id)) out.add(id);
        for (Entry e : ALL) if (there(e.id) && !dock.contains(e.id) && !out.contains(e.id)) out.add(e.id);
        return out;
    }

    /** After the phone was wiped or another account came. */
    static void forget() {
        MADE.clear();
    }
}
