package de.ringsmp.frosch;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Einstellungen der Frosch Mod, gespeichert in config/froschmod.json. */
public final class FroschConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("froschmod.json");
    private static FroschConfig instance = new FroschConfig();

    // ---------- Menu & theme ----------
    /** Accent color of the menu and HUD (RGB). */
    public int accent = 0x4ADE80;
    public boolean uiSounds = true;
    public boolean uiAnimations = true;
    public boolean toasts = true;
    /** Frosch button in the top left of the title and pause screen. */
    public boolean menuButton = true;
    /** Pages with a "NEW" badge that were already opened. */
    public List<String> seenPages = new ArrayList<>();

    // ---------- Starter packs ----------
    /** Download the Frosch starter packs from Modrinth on the first start. */
    public boolean starterAutoInstall = true;
    /** Modrinth project id -> file name in the resourcepacks folder. */
    public Map<String, String> starterFiles = new LinkedHashMap<>();
    /** Project ids the automatic install already tried (deleted packs are not downloaded again). */
    public List<String> starterTried = new ArrayList<>();
    /** Last look preset the player picked ("" = none yet). */
    public String lookPreset = "";

    // ---------- Keystrokes ----------
    public boolean keystrokes = false;
    public boolean keystrokesCps = true;
    public boolean keystrokesSpace = true;

    // ---------- Block outline ----------
    public boolean outlineEnabled = false;
    public int outlineColor = 0x4ADE80;
    /** 1 thin ... 5 extra thick */
    public int outlineWidth = 3;
    public boolean outlineRainbow = false;

    // ---------- Cape (only you see it) ----------
    public boolean capeEnabled = false;
    public int capeStyle = 0;

    // ---------- HUD positions (fractions of the free screen space, -1 = default) ----------
    public float hudX = -1, hudY = -1;
    public float keysX = -1, keysY = -1;

    // ---------- HUD ----------
    public boolean hudEnabled = true;
    public boolean hudFps = true;
    public boolean hudCoords = true;
    public boolean hudClock = true;
    public boolean hudGiveaway = true;
    public boolean hudTotems = true;
    public boolean hudArmor = false;
    /** 0 = oben links, 1 = oben rechts, 2 = unten links, 3 = unten rechts */
    public int hudCorner = 0;

    // ---------- Warnungen (nur eigene Ausrüstung) ----------
    public boolean armorWarn = true;
    public int armorWarnPercent = 15;
    public boolean toolWarn = true;
    public int toolWarnPercent = 10;
    public boolean warnSound = true;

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
    /** Muster für eingehende PNs. Gruppen: name, msg */
    public List<String> pmPatternsIn = new ArrayList<>(List.of(
            "(?<name>[A-Za-z0-9_]{3,16}) ?(?:->|→) ?(?:mir|me|dir|you)\\]? ?:? (?<msg>.+)",
            "(?:Von|From) (?<name>[A-Za-z0-9_]{3,16}) ?: (?<msg>.+)",
            "(?<name>[A-Za-z0-9_]{3,16}) (?:flüstert dir zu|whispers to you): (?<msg>.+)"));
    /** Muster für ausgehende PNs. Gruppen: name, msg */
    public List<String> pmPatternsOut = new ArrayList<>(List.of(
            "(?:mir|me|ich|du|you) ?(?:->|→) ?(?<name>[A-Za-z0-9_]{3,16})\\]? ?:? (?<msg>.+)",
            "(?:An|To) (?<name>[A-Za-z0-9_]{3,16}) ?: (?<msg>.+)",
            "(?:Du flüsterst (?<name>[A-Za-z0-9_]{3,16}) zu|You whisper to (?<name2>[A-Za-z0-9_]{3,16})): (?<msg>.+)"));
    /** Befehl zum Antworten, ohne /. {name} und {text} werden ersetzt. */
    public String msgCommand = "msg {name} {text}";

    // ---------- TPA-Wächter ----------
    public boolean tpaGuard = true;
    public List<String> tpaToYouPatterns = new ArrayList<>(List.of(
            "(?<name>[A-Za-z0-9_]{3,16}) (?:möchte sich zu dir teleportieren|hat angefragt, sich zu dir zu teleportieren|has requested to teleport to you|wants to teleport to you)"));
    public List<String> tpaHerePatterns = new ArrayList<>(List.of(
            "(?<name>[A-Za-z0-9_]{3,16}) (?:möchte, dass du dich zu (?:ihm|ihr|ihnen) teleportierst|hat angefragt, dass du dich zu (?:ihm|ihr|ihnen) teleportierst|has requested that you teleport to them|wants you to teleport to them)"));
    public List<String> trustedPlayers = new ArrayList<>();

    // ---------- Fadenkreuz ----------
    public boolean crosshairCustom = false;
    /** 0 Kreuz, 1 Punkt, 2 Kreuz + Punkt, 3 Ring, 4 T-Form */
    public int crosshairStyle = 0;
    public int crosshairColor = 0xFF3DDC84;
    public int crosshairSize = 4;
    public int crosshairGap = 2;
    public int crosshairThickness = 1;
    public boolean crosshairOutline = true;

    // ---------- Optik ----------
    public boolean particlesBlock = true;
    public boolean particlesTotem = true;
    public boolean particlesFirework = true;
    public boolean particlesExplosion = true;
    public boolean particlesPotion = true;
    public boolean particlesGust = true;
    /** 0 normal, 1 niedrig, 2 aus */
    public int fireOverlay = 0;
    public boolean totemAnimation = true;
    public boolean itemInfo = true;
    public boolean streamerMode = false;

    // ---------- Sounds (Prozent je Gruppe) ----------
    public Map<String, Integer> soundVolumes = new LinkedHashMap<>();

    // ---------- Texturen (Kategorie -> Stil) ----------
    public Map<String, String> textureMix = new LinkedHashMap<>();

    // ---------- Hit color / totem colors / sky ----------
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

    // ---------- Fight kits ----------
    public Map<String, Map<String, Integer>> kits = new LinkedHashMap<>();
    public String activeKit = "";
    public boolean kitHud = true;

    // ---------- Money tracker ----------
    public boolean moneyTracker = true;
    public boolean moneyHud = false;
    public List<String> moneyPatternsIn = new ArrayList<>(List.of(
            "^\\$?(?<amount>[0-9][0-9.,]*[kKmMbB]?) has been added to your account",
            "^You (?:have )?received \\$?(?<amount>[0-9][0-9.,]*[kKmMbB]?)",
            "^You sold .* for \\$?(?<amount>[0-9][0-9.,]*[kKmMbB]?)",
            "^\\$?(?<amount>[0-9][0-9.,]*[kKmMbB]?) wurden? (?:deinem Konto gutgeschrieben|zu deinem Konto hinzugefügt)",
            "^Du hast \\$?(?<amount>[0-9][0-9.,]*[kKmMbB]?)\\$? von .* erhalten"));
    public List<String> moneyPatternsOut = new ArrayList<>(List.of(
            "^\\$?(?<amount>[0-9][0-9.,]*[kKmMbB]?) has been taken from your account",
            "^You (?:have )?(?:paid|sent) \\$?(?<amount>[0-9][0-9.,]*[kKmMbB]?)",
            "^\\$?(?<amount>[0-9][0-9.,]*[kKmMbB]?) wurden? von deinem Konto abgezogen",
            "^Du hast \\$?(?<amount>[0-9][0-9.,]*[kKmMbB]?)\\$? an .* (?:gezahlt|gesendet|überwiesen)"));
    /** date (yyyy-mm-dd) -> amount */
    public Map<String, Double> moneyEarned = new LinkedHashMap<>();
    public Map<String, Double> moneySpent = new LinkedHashMap<>();

    // ---------- Emotes ----------
    public boolean emotes = true;
    public Map<String, String> customEmotes = new LinkedHashMap<>();

    // ---------- Farbcodes ----------
    public int colorFormat = 0;
    public boolean colorBold = false;
    public String colorFrom = "3DDC84";
    public String colorTo = "B8F5C8";
    public List<ColorTemplate> colorTemplates = new ArrayList<>();

    // ---------- Giveaway ----------
    public boolean giveawayChatReminder = true;
    public String giveawayPrize = "10m";
    public int giveawayHour = 20;
    public int giveawayMinute = 0;
    public String giveawayInfo = "Only for Frosch Mod players: everyone who plays on RingSmp with the mod is entered automatically, once per day. The winner is drawn automatically and shown here and in chat.";
    /** Automatisch an der Auslosung teilnehmen (Name + UUID gehen an den Giveaway-Server). */
    public boolean giveawayAutoJoin = true;
    /** Adresse des Giveaway-Servers (Cloudflare Worker), ohne / am Ende. */
    public String giveawayServer = "https://frosch-giveaway.slyrexgooger.workers.dev";
    /** Teilnahme nur, wenn Adresse, Name in der Serverliste oder Beschreibung eines dieser Wörter enthält (Komma-Liste, Leer- und Sonderzeichen zählen nicht). */
    public String giveawayServerMatch = "ringsmp,ringmc,valeqs";
    /** Tage, an denen man schon drin ist: "datum:uuid". */
    public List<String> giveawayJoined = new ArrayList<>();
    /** Optional: Befehl, den der Teilnehmen-Knopf sendet, z. B. "giveaway join" (ohne /). Leer = kein Knopf. */
    public String giveawayJoinCommand = "";
    /** Optional: Adresse einer JSON-Datei {"2026-12-14": "Spielername", ...} mit den Gewinnern. */
    public String giveawayWinnersUrl = "";
    /** Gewinner pro Tag (Datum im Format JJJJ-MM-TT), falls keine Adresse gesetzt ist. */
    public Map<String, String> giveawayWinners = new LinkedHashMap<>();

    // ---------- To-dos ----------
    public List<Todo> todos = new ArrayList<>();

    public static final class Todo {
        public String text;
        public boolean done;

        public Todo() {
        }

        public Todo(String text) {
            this.text = text;
        }
    }

    public static final class ColorTemplate {
        public String text;
        public String from;
        public String to;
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

    public static FroschConfig get() {
        return instance;
    }

    public static void load() {
        if (Files.exists(FILE)) {
            try {
                FroschConfig loaded = GSON.fromJson(Files.readString(FILE, StandardCharsets.UTF_8), FroschConfig.class);
                if (loaded != null) instance = loaded;
            } catch (Exception e) {
                FroschClient.LOG.warn("Konnte froschmod.json nicht lesen, nutze Standardwerte", e);
            }
        }
        FroschConfig d = new FroschConfig();
        FroschConfig c = instance;
        if (c.giveawayWinners == null) c.giveawayWinners = d.giveawayWinners;
        if (c.todos == null) c.todos = d.todos;
        if (c.adWords == null) c.adWords = d.adWords;
        if (c.mentionWords == null) c.mentionWords = d.mentionWords;
        if (c.secondChatWords == null) c.secondChatWords = d.secondChatWords;
        if (c.pmPatternsIn == null) c.pmPatternsIn = d.pmPatternsIn;
        if (c.pmPatternsOut == null) c.pmPatternsOut = d.pmPatternsOut;
        if (c.tpaToYouPatterns == null) c.tpaToYouPatterns = d.tpaToYouPatterns;
        if (c.tpaHerePatterns == null) c.tpaHerePatterns = d.tpaHerePatterns;
        if (c.trustedPlayers == null) c.trustedPlayers = d.trustedPlayers;
        if (c.soundVolumes == null) c.soundVolumes = d.soundVolumes;
        if (c.colorTemplates == null) c.colorTemplates = d.colorTemplates;
        if (c.textureMix == null) c.textureMix = d.textureMix;
        if (c.msgCommand == null) c.msgCommand = d.msgCommand;
        if (c.kits == null) c.kits = d.kits;
        if (c.activeKit == null) c.activeKit = "";
        if (c.moneyPatternsIn == null) c.moneyPatternsIn = d.moneyPatternsIn;
        if (c.moneyPatternsOut == null) c.moneyPatternsOut = d.moneyPatternsOut;
        if (c.moneyEarned == null) c.moneyEarned = d.moneyEarned;
        if (c.moneySpent == null) c.moneySpent = d.moneySpent;
        if (c.customEmotes == null) c.customEmotes = d.customEmotes;
        if (c.giveawayInfo == null || c.giveawayInfo.startsWith("Sei zur Ziehung") || c.giveawayInfo.startsWith("Be online on RingSmp")) c.giveawayInfo = d.giveawayInfo;
        if (c.giveawayServer == null || c.giveawayServer.isBlank()) c.giveawayServer = d.giveawayServer;
        // valeqs.de is the old RingSmp address, many players still join with it
        if (c.giveawayServerMatch == null || c.giveawayServerMatch.equals("ringsmp") || c.giveawayServerMatch.equals("ringsmp,ringmc")) c.giveawayServerMatch = d.giveawayServerMatch;
        if (c.giveawayJoined == null) c.giveawayJoined = d.giveawayJoined;
        if (c.colorFrom == null) c.colorFrom = d.colorFrom;
        if (c.colorTo == null) c.colorTo = d.colorTo;
        if (c.starterFiles == null) c.starterFiles = d.starterFiles;
        if (c.starterTried == null) c.starterTried = d.starterTried;
        if (c.lookPreset == null) c.lookPreset = d.lookPreset;
        if (c.seenPages == null) c.seenPages = d.seenPages;
        if (c.accent == 0) c.accent = d.accent;
        save();
    }

    public static void save() {
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(instance), StandardCharsets.UTF_8);
        } catch (IOException e) {
            FroschClient.LOG.warn("Konnte froschmod.json nicht speichern", e);
        }
    }
}
