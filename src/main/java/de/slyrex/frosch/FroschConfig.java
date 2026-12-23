package de.slyrex.frosch;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import de.slyrex.frosch.feature.Cape;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Settings of the Frosch Mod, saved in config/froschmod.json. */
public final class FroschConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("froschmod.json");
    private static FroschConfig instance = new FroschConfig();

    // ---------- Menu and theme ----------
    /** Accent color of the menu and HUD (RGB). */
    public int accent = 0x4ADE80;
    public boolean uiSounds = true;
    public boolean uiAnimations = true;
    public boolean toasts = true;
    /** Frosch button in the top left of the title and pause screen. */
    public boolean menuButton = true;
    /** New pages that were already opened. */
    public List<String> seenPages = new ArrayList<>();
    /** Hides coordinates in the HUD and the text of private messages. */
    public boolean streamerMode = false;

    // ---------- Starter packs ----------
    /** Download the Frosch starter packs from Modrinth on the first start. */
    public boolean starterAutoInstall = true;
    /** Modrinth project id -> file name in the resourcepacks folder. */
    public Map<String, String> starterFiles = new LinkedHashMap<>();
    /** Project ids the automatic install already tried (deleted packs are not downloaded again). */
    public List<String> starterTried = new ArrayList<>();
    /** Last look preset the player picked ("" = none yet). */
    public String lookPreset = "";

    // ---------- HUD ----------
    /** Parts of the HUD that were moved or resized: part id -> place. */
    public Map<String, Spot> hudSpots = new LinkedHashMap<>();
    public boolean hudEnabled = true;
    public boolean hudFps = true;
    public boolean hudPing = false;
    public boolean hudCoords = true;
    public boolean hudClock = true;
    public boolean hudSession = false;
    public boolean hudTotems = true;
    public boolean hudArmor = false;
    public boolean hudEffects = false;
    public boolean hudTimers = true;
    public boolean hudTodos = true;

    /** Place of a HUD part as a fraction of the free screen space (0 = left or top, 1 = right or bottom). */
    public static final class Spot {
        public float x = -1, y = -1, size = 1;
    }

    // ---------- Keystrokes ----------
    public boolean keystrokes = false;
    public boolean keystrokesCps = true;
    public boolean keystrokesSpace = true;

    // ---------- Compass and places ----------
    public boolean compass = false;
    public boolean compassDegrees = true;
    public boolean compassCoords = false;
    public boolean compassPlaces = true;
    public int compassWidth = 200;
    public List<Place> places = new ArrayList<>();
    /** Remember where you died. */
    public boolean placesDeath = true;

    /** Coordinates the player saved. */
    public static final class Place {
        public String name = "";
        public int x, y, z;
        /** Server address or world name, and the dimension. */
        public String world = "", dimension = "overworld";
        public int color = 0x4ADE80;
        public boolean shown = true;
        /** The place of the last death; there is one per world. */
        public boolean death;
        public long time;
    }

    // ---------- Warnings (own gear only) ----------
    public boolean armorWarn = true;
    public int armorWarnPercent = 15;
    public boolean toolWarn = true;
    public int toolWarnPercent = 10;
    public boolean warnSound = true;

    // ---------- Zoom ----------
    public boolean zoom = true;
    public int zoomFactor = 4;
    public boolean zoomSmooth = true;
    public boolean zoomScroll = true;

    // ---------- Crosshair ----------
    public boolean crosshairCustom = false;
    /** Index in Crosshair.STYLES. */
    public int crosshairStyle = 0;
    public int crosshairColor = 0x4ADE80;
    public int crosshairSize = 4;
    public int crosshairGap = 2;
    public int crosshairThickness = 1;
    public int crosshairOpacity = 100;
    public boolean crosshairOutline = true;
    public boolean crosshairRainbow = false;
    /** Gets wider while moving and hitting. */
    public boolean crosshairDynamic = false;
    /** Half-size pixels. */
    public boolean crosshairFine = false;
    /** Small bar below the crosshair while the attack is loading. */
    public boolean crosshairCooldown = true;
    /** The painted crosshair as a share code. */
    public String crosshairPixels = "";

    // ---------- Block outline ----------
    public boolean outlineEnabled = false;
    public int outlineColor = 0x4ADE80;
    /** 1 thin ... 5 extra thick */
    public int outlineWidth = 3;
    public boolean outlineRainbow = false;

    // ---------- Cape and cosmetics ----------
    public boolean capeEnabled = false;
    /** Id of the cape, see Cape. */
    public String cape = "frog";
    /** Ids from the Wardrobe, "" = nothing. */
    public String hat = "", wings = "", buddy = "", aura = "", killEffect = "";
    /** Kill effects also for mobs, and with sounds. */
    public boolean killMobs = true;
    public boolean killSound = true;
    /** Tell the other players with the mod what you wear (cape and cosmetics), and see what they wear. */
    public boolean shareLook = true;
    public boolean seeLooks = true;
    /** Auras and kill effects of others. */
    public boolean seeEffects = true;
    /** What the server knows about this player ("uuid:look"), and since when. */
    public String lookSent = "";
    public long lookSentAt;

    // ---------- Textures, colors, sky ----------
    /** Mixer category -> style. */
    public Map<String, String> textureMix = new LinkedHashMap<>();
    public boolean hitColorEnabled = false;
    public int hitColor = 0x3DDC84;
    /** Alpha of the hit overlay, 0-255 (vanilla 178) */
    public int hitColorAlpha = 150;
    /** 0 vanilla, 1 frog, 2 gold, 3 ruby, 4 ice, 5 purple, 6 rainbow */
    public int totemColors = 0;
    public boolean skyEnabled = false;
    public int skyColor = 0x7FD8B0;
    public int skyStrength = 60;
    /** 0 = own color, otherwise one of Looks.SKY_PRESETS */
    public int skyPreset = 0;

    // ---------- Item model ----------
    /** Size and position per item, key is the item id like "minecraft:totem_of_undying". */
    public Map<String, ItemLook> itemLooks = new LinkedHashMap<>();

    public static final class ItemLook {
        /** Percent. */
        public int ground = 100, hand = 100;
        /** Hundredths of a block. */
        public int handX, handY, handZ;
        /** Degrees. */
        public int tiltX, tiltY, tiltZ;

        public boolean isDefault() {
            return ground == 100 && hand == 100 && handX == 0 && handY == 0 && handZ == 0 && tiltX == 0 && tiltY == 0 && tiltZ == 0;
        }
    }

    // ---------- Effects and sounds ----------
    public boolean particlesBlock = true;
    public boolean particlesTotem = true;
    public boolean particlesFirework = true;
    public boolean particlesExplosion = true;
    public boolean particlesPotion = true;
    public boolean particlesGust = true;
    /** 0 normal, 1 low, 2 off */
    public int fireOverlay = 0;
    public boolean totemAnimation = true;
    /** Percent per sound group. */
    public Map<String, Integer> soundVolumes = new LinkedHashMap<>();

    // ---------- Item info ----------
    public boolean itemInfo = true;
    public boolean ahPrices = true;
    public boolean shulkerPreview = true;

    // ---------- Fight kits ----------
    public Map<String, Map<String, Integer>> kits = new LinkedHashMap<>();
    public String activeKit = "";
    public boolean kitHud = true;

    // ---------- Chat ----------
    public boolean chatTimestamps = false;
    public boolean adBlock = true;
    public List<String> adWords = new ArrayList<>(List.of("discord.gg", "kauft bei", "billig zu verkaufen", "store.", "/shop"));
    public boolean mentions = true;
    public boolean mentionSound = true;
    public List<String> mentionWords = new ArrayList<>();
    public boolean secondChat = true;
    public boolean secondChatPms = true;
    public boolean secondChatHidePmsInMain = false;
    public List<String> secondChatWords = new ArrayList<>();
    /** Patterns for incoming private messages. Groups: name, msg */
    public List<String> pmPatternsIn = new ArrayList<>(List.of(
            "(?<name>[A-Za-z0-9_]{3,16}) ?(?:->|→) ?(?:mir|me|dir|you)\\]? ?:? (?<msg>.+)",
            "(?:Von|From) (?<name>[A-Za-z0-9_]{3,16}) ?: (?<msg>.+)",
            "(?<name>[A-Za-z0-9_]{3,16}) (?:flüstert dir zu|whispers to you): (?<msg>.+)"));
    /** Patterns for outgoing private messages. Groups: name, msg */
    public List<String> pmPatternsOut = new ArrayList<>(List.of(
            "(?:mir|me|ich|du|you) ?(?:->|→) ?(?<name>[A-Za-z0-9_]{3,16})\\]? ?:? (?<msg>.+)",
            "(?:An|To) (?<name>[A-Za-z0-9_]{3,16}) ?: (?<msg>.+)",
            "(?:Du flüsterst (?<name>[A-Za-z0-9_]{3,16}) zu|You whisper to (?<name2>[A-Za-z0-9_]{3,16})): (?<msg>.+)"));
    /** Command for replies, without the slash. {name} and {text} are replaced. */
    public String msgCommand = "msg {name} {text}";

    // ---------- Player check ----------
    /** Warn about teleport requests from players who are not trusted. */
    public boolean tpaGuard = true;
    public List<String> tpaToYouPatterns = new ArrayList<>(List.of(
            "(?<name>[A-Za-z0-9_]{3,16}) (?:möchte sich zu dir teleportieren|hat angefragt, sich zu dir zu teleportieren|has requested to teleport to you|wants to teleport to you)"));
    public List<String> tpaHerePatterns = new ArrayList<>(List.of(
            "(?<name>[A-Za-z0-9_]{3,16}) (?:möchte, dass du dich zu (?:ihm|ihr|ihnen) teleportierst|hat angefragt, dass du dich zu (?:ihm|ihr|ihnen) teleportierst|has requested that you teleport to them|wants you to teleport to them)"));
    public List<String> trustedPlayers = new ArrayList<>();
    /** Look up the votes of players who write you or want to teleport. */
    public boolean checkStrangers = true;
    /** Own votes by name in small letters. The server does not tell anybody who voted, so the mod remembers them. */
    public Map<String, Integer> myVotes = new LinkedHashMap<>();
    /** Names looked up last, newest first. */
    public List<String> checkedPlayers = new ArrayList<>();

    // ---------- Emojis ----------
    /** Turn :heart: into a heart when a message is sent. */
    public boolean emotes = true;
    /** Button next to the chat input. */
    public boolean emojiButton = true;
    public Map<String, String> customEmotes = new LinkedHashMap<>();
    public List<String> emojiFavorites = new ArrayList<>();
    public List<String> emojiRecent = new ArrayList<>();

    // ---------- Color text ----------
    public int colorFormat = 0;
    public boolean colorBold = false;
    public String colorFrom = "3DDC84";
    public String colorTo = "B8F5C8";
    public List<ColorTemplate> colorTemplates = new ArrayList<>();

    public static final class ColorTemplate {
        public String text, from, to;
        public boolean bold;

        public ColorTemplate() {
        }

        public ColorTemplate(String text, String from, String to, boolean bold) {
            this.text = text;
            this.from = from;
            this.to = to;
            this.bold = bold;
        }
    }

    // ---------- Calculator ----------
    /** Show the calculator next to inventories, and whether it is unfolded. */
    public boolean calcInventory = true;
    public boolean calcOpen = false;
    /** Also next to chests and server menus. */
    public boolean calcChests = true;
    /** Where the player dragged it, as a fraction of the free space (-1 = next to the inventory). */
    public float calcX = -1, calcY = -1;
    public List<String> calcHistory = new ArrayList<>();

    // ---------- To-dos and timers ----------
    public List<Todo> todos = new ArrayList<>();
    public List<Timer> timers = new ArrayList<>();

    public static final class Todo {
        public String text;
        public boolean done;

        public Todo() {
        }

        public Todo(String text) {
            this.text = text;
        }
    }

    public static final class Timer {
        public String name = "";
        public int seconds;
        /** Time in milliseconds when it rings; 0 = not running. */
        public long endsAt;
        /** Milliseconds that were left when it was paused; 0 = not paused. */
        public long left;
    }

    // ---------- Frosch server ----------
    /** Address of the server for votes and cosmetics (Cloudflare Worker). Empty = none. */
    public String froschServer = "https://frosch-giveaway.slyrexgooger.workers.dev";

    // ---------- loading and saving ----------

    public static FroschConfig get() {
        return instance;
    }

    public static void load() {
        if (Files.exists(FILE)) {
            try {
                JsonObject json = GSON.fromJson(Files.readString(FILE, StandardCharsets.UTF_8), JsonObject.class);
                FroschConfig loaded = GSON.fromJson(json, FroschConfig.class);
                if (loaded != null) {
                    instance = loaded;
                    loaded.takeOver(json);
                }
            } catch (Exception e) {
                FroschClient.LOG.warn("Could not read froschmod.json, using the default settings", e);
                keepBroken();
            }
        }
        instance.fillGaps();
        save();
    }

    /** The unreadable file stays next to the new one, so that places and to-dos can be saved from it. */
    private static void keepBroken() {
        try {
            Files.copy(FILE, FILE.resolveSibling("froschmod.broken.json"), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            FroschClient.LOG.warn("Could not keep the broken settings", e);
        }
    }

    /** Values that are null (edited by hand or broken) go back to their default. */
    private void fillGaps() {
        FroschConfig defaults = new FroschConfig();
        for (Field f : FroschConfig.class.getFields()) {
            if (Modifier.isStatic(f.getModifiers())) continue;
            try {
                if (f.get(this) == null) f.set(this, f.get(defaults));
            } catch (IllegalAccessException e) {
                FroschClient.LOG.warn("Setting {}: {}", f.getName(), e.toString());
            }
        }
        places.removeIf(p -> p == null || p.name == null || p.world == null || p.dimension == null);
        timers.removeIf(t -> t == null || t.name == null);
        todos.removeIf(t -> t == null || t.text == null);
        if (accent == 0) accent = defaults.accent;
    }

    /** Settings of version 2 that are stored in another way now. */
    private void takeOver(JsonObject old) {
        if (old.has("hudCorner") && (hudSpots == null || hudSpots.isEmpty())) {
            hudSpots = new LinkedHashMap<>();
            int corner = old.get("hudCorner").getAsInt();
            float x = number(old, "hudX"), y = number(old, "hudY");
            if (x >= 0 && y >= 0) spot("info", x, y);
            else if (corner > 0) spot("info", corner % 2, corner / 2);
            x = number(old, "keysX");
            y = number(old, "keysY");
            if (x >= 0 && y >= 0) spot("keys", x, y);
        }
        if (old.has("capeStyle") && !old.has("cape")) cape = Cape.oldId(old.get("capeStyle").getAsInt());
        crosshairColor &= 0xFFFFFF;
    }

    private static float number(JsonObject o, String key) {
        return o.has(key) ? o.get(key).getAsFloat() : -1;
    }

    private void spot(String id, float x, float y) {
        Spot s = new Spot();
        s.x = x;
        s.y = y;
        hudSpots.put(id, s);
    }

    public static void save() {
        try {
            Files.createDirectories(FILE.getParent());
            // written next to it first: a crash while writing must not cost all settings
            Path fresh = FILE.resolveSibling("froschmod.json.tmp");
            Files.writeString(fresh, GSON.toJson(instance), StandardCharsets.UTF_8);
            Files.move(fresh, FILE, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            FroschClient.LOG.warn("Could not save froschmod.json", e);
        }
    }
}
