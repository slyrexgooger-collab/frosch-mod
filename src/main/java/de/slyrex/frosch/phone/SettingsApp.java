package de.slyrex.frosch.phone;

import de.slyrex.frosch.ui.SecretLook;
import com.google.gson.JsonObject;
import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.config.PhoneSettings;
import de.slyrex.frosch.feature.Gallery;
import de.slyrex.frosch.feature.Secrets;
import de.slyrex.frosch.ui.Anim;
import de.slyrex.frosch.ui.Coin;
import de.slyrex.frosch.ui.FroschScreen;
import de.slyrex.frosch.ui.Gfx;
import de.slyrex.frosch.ui.Icon;
import de.slyrex.frosch.ui.Scroll;
import de.slyrex.frosch.ui.TextField;
import de.slyrex.frosch.ui.Ui;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;

/** Everything that can be changed on the phone. */
final class SettingsApp extends App {
    private enum View {
        MAIN("Settings"), WALLPAPER("Wallpaper"), LOOK("Look"), SOUNDS("Sounds"), CALLS("Calls"), ONLINE("Online"), CODE("Enter a code"), ABOUT("About");

        final String title;

        View(String title) {
            this.title = title;
        }
    }

    private final Scroll list = new Scroll();
    private final TextField code = new TextField("Your code", 40).bare().enter(this::enter);
    private View view = View.MAIN;
    private String said = "";
    private boolean right;
    private long opened;

    @Override
    boolean back() {
        if (view == View.MAIN) return false;
        go(View.MAIN);
        return true;
    }

    private void go(View v) {
        view = v;
        said = "";
        list.top();
        Ui.focus(v == View.CODE ? code : null);
    }

    @Override
    void closed() {
        FroschConfig.save();
    }

    @Override
    void draw() {
        PhoneSettings s = Phone.settings();
        float top = view == View.MAIN ? y1 : Kit.bar(y1, "Settings", () -> go(View.MAIN), view.title);
        int start = list.begin(x1, top, x2, y2);
        float y = view == View.MAIN ? Kit.title("Settings", start + 3) : start + 9;
        y = switch (view) {
            case MAIN -> main(s, y);
            case WALLPAPER -> wallpapers(s, y);
            case LOOK -> look(s, y);
            case SOUNDS -> sounds(s, y);
            case CALLS -> calls(s, y);
            case ONLINE -> online(s, y);
            case CODE -> code(y);
            case ABOUT -> about(y);
        };
        list.end(start, (int) y);
    }

    private float main(PhoneSettings s, float y) {
        Kit.Group g = new Kit.Group("me", y);
        String me = People.me();
        g.person(me, People.name(me), !s.started ? "Not set up" : Line.on() ? "Online" : s.online ? "No connection" : "Airplane mode", Line.on(), () -> go(View.ONLINE));
        y = g.end();
        g = new Kit.Group("settings1", y);
        g.toggle(Icon.PLANE, Style.ORANGE, "Airplane mode", !s.online, v -> s.online = !v);
        g.toggle(Icon.MOON, Style.INDIGO, "Do not disturb", s.quiet, v -> s.quiet = v);
        g.link(Icon.USERS, Style.BLUE, "Online and privacy", null, () -> go(View.ONLINE));
        y = g.end();
        g = new Kit.Group("settings2", y);
        g.link(Icon.IMAGE, Style.TEAL, "Wallpaper", Wallpaper.title(s.wallpaper), () -> go(View.WALLPAPER));
        g.link(Icon.BRUSH, Style.PURPLE, "Look", Style.COVERS[Math.floorMod(s.cover, Style.COVERS.length)].equals("None") ? null : Style.COVERS[Math.floorMod(s.cover, Style.COVERS.length)], () -> go(View.LOOK));
        g.link(Icon.BELL, Style.PINK, "Sounds", Tone.ringtone().title, () -> go(View.SOUNDS));
        g.link(Icon.PHONE, Style.GREEN, "Calls", null, () -> go(View.CALLS));
        y = g.end();
        g = new Kit.Group("settings3", y);
        g.link(Icon.KEY, 0xFFE0A526, "Enter a code", Secrets.count() == 0 ? null : Secrets.count() + " found", () -> go(View.CODE));
        g.link(Icon.INFO, Style.GRAY, "About", null, () -> go(View.ABOUT));
        return g.end();
    }

    // ---------- wallpaper and look ----------

    private float wallpapers(PhoneSettings s, float y) {
        float gap = 6, cw = (w() - 2 * Kit.PAD - 2 * gap) / 3, ch = cw * 1.75f;
        List<String> all = new ArrayList<>(Wallpaper.all());
        List<Gallery.Shot> photos = Gallery.list(0);
        for (int i = 0; i < Math.min(9, photos.size()); i++) all.add(Wallpaper.PHOTO + photos.get(i).name());
        int photosFrom = Wallpaper.all().size();
        for (int i = 0; i < all.size(); i++) {
            if (i == photosFrom) {
                y += (photosFrom + 2) / 3 * (ch + 15) + 4;
                y = Kit.heading("My photos", y);
            }
            int n = i < photosFrom ? i : i - photosFrom;
            String id = all.get(i);
            float a = x1 + Kit.PAD + n % 3 * (cw + gap), cy = y + n / 3 * (ch + 15);
            if (!Ui.visible(cy, cy + ch + 12)) continue;
            boolean on = id.equals(s.wallpaper);
            if (i < photosFrom) Wallpaper.sample(id, a, cy, a + cw, cy + ch, 6);
            else {
                Gfx.round(a, cy, a + cw, cy + ch, 6, Style.OTHER);
                PhotosApp.photo(Gallery.small(photos.get(n)), a, cy, a + cw, cy + ch, 6);
            }
            if (on) Gfx.outline(a - 1.5f, cy - 1.5f, a + cw + 1.5f, cy + ch + 1.5f, 7, 1.6f, Style.TINT);
            else if (Ui.over(a, cy, a + cw, cy + ch)) Gfx.outline(a, cy, a + cw, cy + ch, 6, 1, 0x90FFFFFF);
            if (i < photosFrom) Gfx.centered(false, 5.3f, Wallpaper.title(id), a + cw / 2, cy + ch + 3.5f, on ? Style.TINT : Style.MUTED);
            Ui.hit(a, cy, a + cw, cy + ch, () -> s.wallpaper = id);
        }
        int rest = all.size() > photosFrom ? all.size() - photosFrom : photosFrom;
        return y + (rest + 2) / 3 * (ch + 15) + 6;
    }

    /** Colored dots to pick from. */
    private float dots(String id, float y, int[] colors, String[] names, int open, IntConsumer set) {
        int cols = 8, rows = (colors.length + cols - 1) / cols;
        float h = rows * 17 + 7, a = x1 + Kit.PAD;
        Gfx.round(a, y, x2 - Kit.PAD, y + h, 9, Style.CARD);
        for (int i = 0; i < colors.length; i++) {
            int n = i;
            float cx = a + (w() - 2 * Kit.PAD) * (i % cols + 0.5f) / cols, cy = y + 12 + i / cols * 17;
            boolean over = Ui.over(cx - 8, cy - 8, cx + 8, cy + 8);
            float on = Anim.to(Anim.id("dot" + id, i), i == open ? 1 : 0, 16);
            Gfx.circle(cx, cy, over ? 6.6f : 6, colors[i]);
            if (on > 0.02f) Gfx.arc(cx, cy, 8.2f, 1.2f, 0, 360, Gfx.alpha(Style.TINT, on));
            Ui.tip(cx - 8, cy - 8, cx + 8, cy + 8, names[i]);
            Ui.hit(cx - 8, cy - 8, cx + 8, cy + 8, () -> set.accept(n));
        }
        return y + h + 11;
    }

    private float look(PhoneSettings s, float y) {
        y = Kit.segments("light", y, new String[]{"Dark", "Light"}, s.light ? 1 : 0, i -> s.light = i == 1);
        y = Kit.heading("Color", y);
        int[] tints = new int[Style.TINTS.length];
        int was = s.tint;
        for (int i = 0; i < tints.length; i++) {
            s.tint = i;
            tints[i] = Style.tint();
        }
        s.tint = was;
        y = dots("tint", y, tints, Style.TINTS, Math.floorMod(s.tint, tints.length), i -> s.tint = i);
        y = Kit.heading("Frame", y);
        int[] frames = new int[Style.FRAMES.length];
        for (int i = 0; i < frames.length; i++) frames[i] = Style.FRAME_COLORS[i][0];
        y = dots("frame", y, frames, Style.FRAMES, Math.floorMod(s.frame, frames.length), i -> s.frame = i);
        Kit.Group g = new Kit.Group("look", y);
        int[] covers = Secrets.open(Style.COVERS.length);
        String[] names = new String[covers.length];
        int on = 0;
        for (int i = 0; i < covers.length; i++) {
            names[i] = Style.COVERS[covers[i]];
            if (covers[i] == s.cover) on = i;
        }
        g.choice("Cover", names, on, i -> s.cover = covers[i]);
        g.choice("Icons", Style.ICONS, s.icons, i -> s.icons = i);
        g.toggle(null, 0, "Widgets", s.widgets, v -> s.widgets = v);
        g.toggle(null, 0, "Buddy on top", s.buddyOnTop, v -> s.buddyOnTop = v);
        y = g.end();
        g = new Kit.Group("look2", y);
        g.choice("Side of the screen", new String[]{"Right", "Middle", "Left"}, s.side, i -> s.side = i);
        g.slider(Icon.EXPAND, "Size", s.size, 50, 100, "%", v -> s.size = v);
        g.toggle(null, 0, "Stays in your hand", s.walk, v -> s.walk = v);
        g.choice("Battery shows", new String[]{"Health", "Food", "Full"}, s.battery, i -> s.battery = i);
        y = g.end();
        g = new Kit.Group("look3", y);
        g.action("Move the icons", Style.TINT, () -> {
            HomeView.edit();
            PhoneScreen.home();
        });
        g.action("Icons as at the start", Style.RED, () -> {
            s.order.clear();
            s.dock = new PhoneSettings().dock;
        });
        y = Kit.note("Stays in your hand: just walk while the phone is open. It gets smaller, and its key makes it big again.", g.end() - 5);
        return Kit.note("You can also right-click the home screen to move the icons.", y);
    }

    // ---------- sounds ----------

    private float sounds(PhoneSettings s, float y) {
        Kit.Group g = new Kit.Group("sounds", y);
        g.slider(Icon.BELL, "Volume", s.volume, 0, 100, "%", v -> s.volume = v);
        y = g.end();
        y = tones("Ringtone", y, Tone.RINGTONES, Math.floorMod(s.ringtone, Tone.RINGTONES.length), i -> s.ringtone = i);
        return tones("Messages", y, Tone.MESSAGES, Math.floorMod(s.tone, Tone.MESSAGES.length), i -> s.tone = i);
    }

    private float tones(String title, float y, Tone[] all, int open, IntConsumer set) {
        y = Kit.heading(title, y);
        Kit.Group g = new Kit.Group(title, y);
        for (int i = 0; i < all.length; i++) {
            int n = i;
            g.own(18, () -> {
                set.accept(n);
                all[n].play();
            }, b -> {
                Kit.text(all[n].title, b[0] + 8, b[1] + 5.4f, Style.TEXT);
                if (n == open) Icon.CHECK.draw(b[2] - 12, b[1] + 9, 9, Style.TINT);
            });
        }
        return g.end();
    }

    // ---------- calls ----------

    /** Microphone and speaker, also shown while somebody calls. */
    static float sound(float y) {
        PhoneSettings s = Phone.settings();
        Kit.Group g = new Kit.Group("level", y);
        int trial = Voice.trial();
        g.own(29, null, b -> {
            // moves only in a call or in the test: the microphone is closed at every other time
            Icon.MIC.draw(b[0] + 13, b[1] + 20, 9, trial == 1 ? Style.ORANGE : Style.MUTED);
            Kit.sub(trial == 1 ? "Say something… " + Voice.trialLeft() : trial == 2 ? "This is what the others hear" : Calls.active() ? "You sound like this" : "Your level", b[0] + 8, b[1] + 5, Style.MUTED);
            float a = b[0] + 22, right = b[2] - 9, k = (right - a) / 24;
            int on = Math.round(24 * Anim.to("micLevel", Math.min(1, Voice.level), 20));
            for (int i = 0; i < 24; i++) Gfx.round(a + i * k, b[1] + 16, a + (i + 0.7f) * k, b[1] + 24, 0.8f, i < on ? i > 20 ? Style.RED : Voice.speaks ? Style.GREEN : Style.GRAY : Style.light ? 0xFFE1E1E6 : 0xFF333336);
        });
        if (!Calls.active()) g.action(trial == 0 ? "Test the microphone" : "Stop", trial == 0 ? Style.TINT : Style.RED, trial == 0 ? Voice::tryOut : Voice::endTrial);
        y = g.end();
        String says = Calls.active() ? Voice.problem : Voice.verdict;
        if (!says.isEmpty()) y = Kit.note(says, y - 5) + 6;
        g = new Kit.Group("sound", y);
        List<String> mics = Voice.devices(true), speakers = Voice.devices(false);
        g.choice("Microphone", names(mics), place(mics, s.microphone), i -> {
            s.microphone = i == 0 ? "" : mics.get(i - 1);
            Voice.restart();
        });
        g.slider(Icon.MIC, "Microphone volume", s.microphoneLevel, 0, 300, "%", v -> s.microphoneLevel = v);
        g.slider(Icon.SHIELD, "Leaves out noise", s.gate, 0, 100, "%", v -> s.gate = v);
        g.choice("Speaker", names(speakers), place(speakers, s.speaker), i -> {
            s.speaker = i == 0 ? "" : speakers.get(i - 1);
            Voice.restart();
        });
        g.slider(Icon.SPEAKER, "Volume of the others", s.callVolume, 0, 200, "%", v -> s.callVolume = v);
        return g.end();
    }

    /** The devices with short names; the first entry is the one the computer uses. */
    private static String[] names(List<String> all) {
        String[] out = new String[all.size() + 1];
        out[0] = "Standard";
        for (int i = 0; i < all.size(); i++) out[i + 1] = Gfx.clip(all.get(i), 58, false, Kit.TEXT);
        return out;
    }

    private static int place(List<String> all, String name) {
        return name.isEmpty() ? 0 : Math.max(0, all.indexOf(name) + 1);
    }

    private float calls(PhoneSettings s, float y) {
        y = sound(y);
        Kit.Group g = new Kit.Group("calls", y);
        g.toggle(null, 0, "Talk only with a key", s.pushToTalk, v -> s.pushToTalk = v);
        if (s.pushToTalk) g.link(null, 0, "Key", Calls.talkKey.isUnbound() ? "Set it in the controls" : Calls.talkKey.getTranslatedKeyMessage().getString(), null);
        g.choice("Video", new String[]{"Saves data", "Normal", "Sharp"}, s.quality, i -> s.quality = i);
        g.toggle(null, 0, "Call on the HUD", s.callPicture, v -> s.callPicture = v);
        return Kit.note("The microphone is only open in a call and in the test, and never when you are muted. The test stays on this computer.", g.end() - 5);
    }

    // ---------- online ----------

    /** Tells the server whether friends see that the player is online. */
    static void hide(boolean on) {
        Phone.settings().hideOnline = on;
        JsonObject o = new JsonObject();
        o.addProperty("t", "hide");
        o.addProperty("on", on);
        Line.send(o);
    }

    private float online(PhoneSettings s, float y) {
        if (!s.started) return Kit.big(Kit.note("The phone is not set up yet, nothing goes to the server.", y), "Set it up", () -> PhoneScreen.app("friends"));
        Kit.Group g = new Kit.Group("online", y);
        g.link(null, 0, "Connection", Line.on() ? "Good" : s.online ? "None" : "Airplane mode", Line.on() ? null : Line::retry);
        g.toggle(null, 0, "Show when I am online", !s.hideOnline, v -> hide(!v));
        g.toggle(null, 0, "Show when I read", s.receipts, v -> s.receipts = v);
        y = g.end();
        if (!Line.on() && s.online && !Line.problem().isEmpty()) y = Kit.note(Line.problem(), y - 5);
        g = new Kit.Group("onlineEnd", y);
        g.action("Turn the phone off", Style.RED, () -> PhoneScreen.sheet("Friends cannot reach you anymore. Your chats stay here.", Kit.sure("Turn it off", () -> s.started = false)));
        g.action("Delete my phone data", Style.RED, () -> PhoneScreen.sheet("Friends, groups, scores and chats are gone for good.", Kit.sure("Delete everything", SettingsApp::wipe)));
        return Kit.note("Deleting takes everything about you off the server, and all chats, calls and notes off this computer.", g.end() - 5);
    }

    private static void wipe() {
        JsonObject o = new JsonObject();
        o.addProperty("t", "wipe");
        if (!Line.send(o)) {
            Phone.say("No connection", "Your data can only be deleted while the phone is connected.");
            return;
        }
        Store.wipe();
        People.forget();
        Phone.NOTICES.clear();
        Apps.forget();
        PhoneScreen.home();
        Phone.say("Deleted", "Your phone data is gone.");
    }

    // ---------- codes ----------

    private void enter() {
        if (code.isEmpty()) return;
        Secrets.Secret found = Secrets.enter(code.get());
        right = found != null;
        opened = Anim.now();
        said = found == null ? "This code does not open anything." : found.title;
        if (found != null) {
            code.clear();
            Ui.focus(null);
            SecretLook.celebrate(found);
            Tone.CONNECTED.play();
        } else Tone.LEFT.play();
    }

    private float code(float y) {
        float shake = said.isEmpty() || right ? 0 : 4 * (float) Math.sin((Anim.now() - opened) / 2.2e7f) * Math.max(0, 1 - (Anim.now() - opened) / 4e8f);
        Gfx.circle(cx() + shake, y + 26, 21, Style.CARD);
        Icon.KEY.draw(cx() + shake, y + 26, 26, 0xFFE0A526);
        y += 56;
        Gfx.centered(true, 10, "Enter a code", cx(), y, Style.TEXT);
        y = Kit.centered("Some codes open secret things.", y + 14, w() - 30, Kit.SUB, Style.MUTED) + 5;
        y = Kit.field(code, y);
        y = Kit.big(y, "Open", this::enter);
        if (!said.isEmpty()) y = Kit.centered(said, y, w() - 24, 7, right ? Style.GREEN : Style.RED) + 6;
        List<Secrets.Secret> all = Secrets.found();
        if (all.isEmpty()) return y;
        y = Kit.heading("Found", y);
        Kit.Group g = new Kit.Group("secrets", y);
        for (Secrets.Secret s : all) g.toggle(Icon.STAR_ON, 0xFFE0A526, s.title, Secrets.on(s), v -> Secrets.set(s, v));
        return Kit.note("Switch it off to get your old design back.", g.end() - 5);
    }

    private float about(float y) {
        Kit.Group g = new Kit.Group("about", y);
        g.link(null, 0, "Name", "Frog-Phone", null);
        g.link(null, 0, "Version", FroschScreen.VERSION, null);
        g.link(null, 0, "Friends", String.valueOf(People.all(People.Bond.FRIEND).size()), null);
        g.link(null, 0, "Messages here", String.valueOf(Store.get().chats.values().stream().mapToInt(c -> c.list.size()).sum()), null);
        g.link(null, 0, "Calls", String.valueOf(Store.get().calls.size()), null);
        return Kit.note("Escape goes back. " + Phone.key.getTranslatedKeyMessage().getString().toUpperCase(java.util.Locale.ROOT) + " opens and closes the phone.", g.end() - 5);
    }

}
