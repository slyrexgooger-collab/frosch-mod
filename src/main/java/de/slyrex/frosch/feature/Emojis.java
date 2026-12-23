package de.slyrex.frosch.feature;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Emojis and signs that Minecraft's own font can show, so everybody sees them. */
public final class Emojis {
    /** The words are only for the search. The color is only for the menu; in the chat they get the color of the text. */
    public record Emoji(String text, String name, String words, int color) {
    }

    public record Group(String title, String sign, List<Emoji> list) {
    }

    /** One line per emoji: sign, name for :name:, then more words, also German ones. */
    private static final String FACES = """
            😀 grin lachen happy
            😃 happy froh lachen
            😄 laugh lachen happy
            😁 beam zähne grinsen
            😆 haha lachen xd
            😅 sweat schweiß puh
            😂 joy tränen lachen lol
            🤣 rofl lol boden lachen
            🙂 fine lächeln ok
            🙃 upside kopf ironie
            😉 wink zwinkern
            😊 blush lächeln lieb
            😇 angel engel brav
            🥰 loved verliebt herzen
            😍 hearteyes verliebt augen
            🤩 starstruck sterne wow
            😘 kiss kuss
            😋 yum lecker zunge
            😛 tongue zunge
            😜 crazy zunge frech
            🤪 zany verrückt
            😎 cool sonnenbrille
            🤓 nerd brille
            🥳 party feiern geburtstag
            😏 smirk frech
            😌 relieved entspannt
            😐 neutral egal
            😑 expressionless genervt
            🙄 eyeroll augen genervt
            😒 unamused genervt
            😬 grimace zähne peinlich
            🤔 think denken hmm
            🤨 brow skeptisch
            🤫 shush leise psst
            🤐 zip mund zu
            😳 flushed rot peinlich
            😢 cry weinen traurig
            😭 sob weinen heulen
            😔 pensive traurig
            😞 disappointed enttäuscht
            😤 huff wütend dampf
            😠 angry wütend
            😡 rage wut sauer
            🤬 swear fluchen
            🤯 mindblown explodiert wow
            😱 scream schock angst
            😨 fear angst
            😰 anxious angst schweiß
            🥵 hot heiß
            🥶 cold kalt
            😴 sleep schlafen müde
            🥱 yawn müde gähnen
            🤤 drool sabbern
            🤢 sick übel
            🤮 puke kotzen
            🤡 clown
            🤖 robot roboter
            👽 alien
            👻 ghost geist
            💀 dead tot skull
            😈 devil teufel
            💩 poop kacke
            🎅 santa weihnachtsmann
            """;
    private static final String HANDS = """
            👍 up daumen hoch gut ja
            👎 down daumen runter nein
            👌 ok perfekt
            👋 wave winken hallo hi
            👏 clap klatschen applaus
            🙌 praise jubel hände
            🙏 pray bitte danke
            🤝 deal hand handel trade
            💪 strong stark muskel
            👊 punch faust
            ✊ fist faust
            ✌ peace frieden
            🤞 luck glück finger
            🤘 rock metal
            🤙 callme anruf
            🖕 middle finger
            👈 left links
            👉 right rechts
            👆 above oben
            👇 below unten
            ☝ one eins
            👀 eyes augen schauen
            👁 eye auge
            🧠 brain gehirn
            👂 ear ohr
            👑 king krone könig
            🥷 ninja
            🧙 wizard zauberer
            🧛 vampire vampir
            🧟 zombie
            🕺 dance tanzen
            🏃 run rennen
            """;
    private static final String HEARTS = """
            ❤ heart herz liebe
            🧡 orangeheart herz orange #FF9F43
            💛 yellowheart herz gelb #FFD93D
            💚 greenheart herz grün #3DDC84
            💙 blueheart herz blau #4FA3FF
            💜 purpleheart herz lila #B57FFF
            🖤 blackheart herz schwarz #6B7280
            🤍 whiteheart herz weiß #FFFFFF
            🤎 brownheart herz braun #A9745B
            💔 broken herz gebrochen
            💕 hearts herzen
            💖 sparkheart herz glitzer
            💗 growheart herz
            💘 cupid herz pfeil
            💝 giftheart herz geschenk
            💞 revolving herzen
            💋 lips kuss lippen
            ♥ suit herz karte
            ❣ heartmark herz
            💯 hundred 100 hundert
            🔥 fire feuer lit #FF8A3D
            ✨ sparkles glitzer #FFD166
            💥 boom explosion #FF8A3D
            💫 dizzy schwindelig #FFD166
            💢 anger wut
            💤 zzz schlaf #7FD8FF
            💬 speech sprechblase #E8F0EC
            💭 thought gedanke #E8F0EC
            """;
    private static final String ANIMALS = """
            🐸 froggy frosch frog #3DDC84
            🐶 dog hund
            🐱 cat katze
            🐭 mouse maus
            🐹 hamster
            🐰 bunny hase
            🦊 fox fuchs #FF9F43
            🐻 bear bär #C58A5A
            🐼 panda #FFFFFF
            🐨 koala
            🐯 tiger #FFB347
            🦁 lion löwe #FFC857
            🐮 cow kuh
            🐷 pig schwein #FF9EC4
            🐵 monkey affe
            🙈 seeno affe nicht sehen
            🙉 hearno affe nicht hören
            🙊 speakno affe nicht sagen
            🐔 chicken huhn
            🐧 penguin pinguin
            🐦 bird vogel #7FC8FF
            🦆 duck ente
            🦅 eagle adler
            🦉 owl eule
            🦇 bat fledermaus
            🐺 wolf
            🐗 boar wildschwein
            🐴 horse pferd
            🦄 unicorn einhorn #FF9EE8
            🐝 bee biene #FFD93D
            🦋 butterfly schmetterling #7FC8FF
            🐌 snail schnecke
            🐞 ladybug käfer #FF6B6B
            🕷 spider spinne
            🦂 scorpion skorpion
            🐢 turtle schildkröte #57D68D
            🐍 snake schlange #57D68D
            🐙 octopus krake #FF8FB1
            🦀 crab krabbe #FF6B6B
            🐟 fish fisch #7FC8FF
            🐬 dolphin delfin #7FC8FF
            🐳 whale wal #7FC8FF
            🦈 shark hai #9FB4C8
            🐊 croc krokodil #57D68D
            🐉 dragon drache #57D68D
            🐾 paws pfoten
            """;
    private static final String GAME = """
            ⚔ sword schwert kampf pvp #D7E3EC
            🗡 dagger dolch schwert #D7E3EC
            🛡 shield schild #9FB4C8
            🏹 bow bogen #C58A5A
            ⛏ pickaxe spitzhacke #9FB4C8
            🪓 axe axt #9FB4C8
            🔨 hammer #9FB4C8
            🪦 grave grab rip #9FB4C8
            💣 bomb bombe #9FB4C8
            🧨 tnt dynamit #FF6B6B
            💎 gem diamant diamond #7FF0FF
            🏆 trophy pokal gewinner #FFD166
            🥇 gold erster 1 #FFD166
            🥈 silver zweiter 2 #D7E3EC
            🥉 bronze dritter 3 #D79A6A
            🏅 medal medaille #FFD166
            🎮 game spiel controller
            🎯 target ziel treffer #FF6B6B
            🎲 dice würfel
            🎰 slot casino
            🔮 crystal kristall kugel #C9A2FF
            🧪 potion trank #C9A2FF
            📦 box kiste paket shulker #C58A5A
            🎁 gift geschenk present #FF6B6B
            💰 money geld sack #FFD166
            💵 cash geld dollar #57D68D
            🪙 coin münze geld #FFD166
            💸 spend geld weg #57D68D
            📈 rise steigt hoch #57D68D
            📉 fall sinkt runter #FF6B6B
            🔑 key schlüssel #FFD166
            🔒 lock schloss zu #FFD166
            🔓 unlock schloss offen #FFD166
            🎉 tada party feiern #FF9EE8
            🎊 confetti party #FF9EE8
            🎄 xmas weihnachten baum #3DDC84
            🎃 pumpkin kürbis halloween #FF9F43
            🚀 rocket rakete
            ✈ plane flugzeug
            🚗 car auto #FF6B6B
            🏠 house haus base
            🏰 castle burg #D7E3EC
            ⛺ tent zelt
            🗺 map karte
            🧭 compass kompass
            ⏰ alarm wecker uhr
            ⏳ hourglass sanduhr warten #FFD166
            📢 announce ansage laut
            🔔 bell glocke #FFD166
            🎵 tune musik note
            🎧 headphones kopfhörer musik
            📷 camera foto
            💻 laptop pc
            📱 phone handy
            🔍 lens suchen lupe
            📌 pin
            📝 memo notiz schreiben
            """;
    private static final String NATURE = """
            🌸 blossom blüte blume #FF9EC4
            🌹 rose blume #FF6B6B
            🌻 sunflower sonnenblume #FFD93D
            🌷 tulip tulpe blume #FF9EC4
            🌲 tree baum tanne
            🌴 palm palme
            🌵 cactus kaktus
            🌱 sprout pflanze
            🍀 clover klee glück
            🍁 maple blatt herbst #FF9F43
            🍄 mushroom pilz #FF6B6B
            🌍 earth erde welt #7FC8FF
            🌙 moon mond nacht #FFE8A3
            🌞 sunny sonne #FFD93D
            ⭐ goldstar stern #FFD93D
            🌟 glowstar stern #FFD93D
            🌈 rainbow regenbogen #FF9EE8
            ⛅ cloudy wolke sonne #D7E3EC
            🌧 rain regen #7FC8FF
            🌩 storm gewitter #FFD93D
            ⛄ snowman schneemann #FFFFFF
            🌊 ocean welle meer wasser #4FA3FF
            💧 drop tropfen wasser #7FC8FF
            🍎 apple apfel #FF6B6B
            🍉 melon melone #FF6B6B
            🍓 strawberry erdbeere #FF6B6B
            🍒 cherry kirsche #FF6B6B
            🍌 banana banane #FFD93D
            🍋 lemon zitrone #FFD93D
            🥕 carrot karotte #FF9F43
            🌽 corn mais #FFD93D
            🍞 bread brot #E0A96D
            🧀 cheese käse #FFD93D
            🍗 meat fleisch hähnchen #E0A96D
            🍔 burger essen #E0A96D
            🍟 fries pommes #FFD93D
            🍕 pizza essen #FF9F43
            🌭 hotdog essen #E0A96D
            🍿 popcorn kino #FFE8A3
            🍣 sushi essen #FF9F7F
            🍩 donut essen #FF9EC4
            🍪 cookie keks #E0A96D
            🎂 cake torte geburtstag #FF9EC4
            🍫 chocolate schokolade #C58A5A
            🍬 candy süß #FF9EE8
            ☕ coffee kaffee tee #C58A5A
            🍺 beer bier #FFD166
            🥤 drink trinken #FF6B6B
            """;
    private static final String SIGNS = """
            ✔ check haken ja #57D68D
            ✘ x kreuz nein #FF6B6B
            ✅ yes haken fertig #57D68D
            ❌ no kreuz falsch #FF6B6B
            ❗ important ausrufezeichen achtung #FF6B6B
            ❓ question frage #FF6B6B
            ⚠ warn warnung achtung scam #FFD166
            ⛔ stop verboten #FF6B6B
            🚫 forbidden verboten #FF6B6B
            🆘 sos hilfe #FF6B6B
            🆕 new neu #7FC8FF
            🆓 free kostenlos #7FC8FF
            🔴 red rot kreis #FF6B6B
            🟢 green grün kreis #57D68D
            🔵 blue blau kreis #4FA3FF
            🟡 yellow gelb kreis #FFD93D
            ★ star stern
            ☆ emptystar stern leer
            ✦ spark stern funke
            ✧ sparkle stern funke
            ✪ badge stern kreis
            ❖ ornament raute
            ♛ crown krone dame
            ♜ tower turm schach
            ♞ knight springer schach
            ♦ diamond karo
            ♣ clubs kreuz karte
            ♠ spades pik karte
            ☠ skull totenkopf
            ☣ biohazard gefahr
            ☢ radioactive gefahr
            ☯ yinyang
            ☮ peacesign frieden
            ∞ inf unendlich
            ☀ sun sonne
            ☁ cloud wolke
            ❄ snow schnee flocke
            ⚡ zap blitz strom
            ♪ note musik
            ♫ music musik
            ✿ flower blume
            ❀ flower2 blume
            ☺ smile lächeln
            ☹ sad traurig
            ➜ arrow pfeil
            → toright pfeil rechts
            ← toleft pfeil links
            ↑ toup pfeil hoch
            ↓ todown pfeil runter
            » quoteright pfeil
            « quoteleft pfeil
            • dot punkt
            ● bigdot punkt kreis
            ○ circle kreis
            ■ square quadrat
            □ emptysquare quadrat
            ▲ triangle dreieck
            ▼ triangledown dreieck
            ◆ rhombus raute
            ◇ emptyrhombus raute
            █ block balken
            ░ shade balken
            … dots punkte
            © copyright
            ™ tm marke
            ½ half halb
            € euro geld
            ✉ mail brief post
            ✂ scissors schere
            ✎ pencil stift schreiben
            ⌛ sandglass warten
            ⚒ tools werkzeug
            ⚙ gear zahnrad
            """;
    /** Text art is longer than one sign, so the parts are separated by a line. */
    private static final String[][] ART = {
            {"¯\\_(ツ)_/¯", "shrug", "schulter egal keine ahnung"}, {"(╯°□°)╯︵ ┻━┻", "flip", "tisch werfen wütend"},
            {"┬─┬ノ( º _ ºノ)", "unflip", "tisch zurück ruhig"}, {"( ͡° ͜ʖ ͡°)", "lenny", "gesicht"}, {"(ºдº)", "frog", "frosch wow"},
            {"ಠ_ಠ", "stare", "blick ernst"}, {"ʕ•ᴥ•ʔ", "teddy", "bär"}, {"(•_•)", "look", "blick"}, {"(⌐■_■)", "deal2", "brille cool"},
            {"(ง'̀-'́)ง", "fight", "kampf boxen"}, {"(づ｡◕‿‿◕｡)づ", "hug", "umarmung"}, {"(╥﹏╥)", "tears", "weinen traurig"},
            {"ᕕ(ᐛ)ᕗ", "walk", "laufen froh"}, {"♪┏(・o･)┛♪", "dancing", "tanzen musik"}, {"(｡♥‿♥｡)", "inlove", "verliebt"},
            {"ᴳᴳ", "gg", "gut gespielt"}, {"\\(^o^)/", "yay", "jubel"}, {"(-_-) zzz", "tired", "müde schlafen"}, {">:(", "mad", "wütend"},
            {"★彡", "shooting", "sternschnuppe"}, {"▬▬ι═══════ﺤ", "blade", "schwert"}, {"⚔ GG ⚔", "ggsword", "gut gespielt"}};

    public static final List<Group> GROUPS = List.of(
            new Group("Faces", "😀", parse(FACES, 0xFFFFD166)), new Group("Hands and people", "👍", parse(HANDS, 0xFFFFC79A)),
            new Group("Hearts and feelings", "❤", parse(HEARTS, 0xFFFF6B81)), new Group("Animals", "🐸", parse(ANIMALS, 0xFFD9C2A8)),
            new Group("Game and things", "⚔", parse(GAME, 0xFF9FD0FF)), new Group("Nature and food", "🌸", parse(NATURE, 0xFF6FDC8C)),
            new Group("Signs", "★", parse(SIGNS, 0xFFE8F0EC)), new Group("Text art", "ツ", art()));

    private static final Map<String, Emoji> BY_NAME = new LinkedHashMap<>(), BY_TEXT = new LinkedHashMap<>();

    static {
        for (Group g : GROUPS) {
            for (Emoji e : g.list) {
                BY_NAME.putIfAbsent(e.name, e);
                BY_TEXT.putIfAbsent(e.text, e);
            }
        }
    }

    private Emojis() {
    }

    private static List<Emoji> parse(String lines, int color) {
        List<Emoji> out = new ArrayList<>();
        for (String line : lines.split("\n")) {
            String[] p = line.trim().split(" ", 3);
            if (p.length < 2) continue;
            String words = p.length > 2 ? p[2] : "";
            int own = color, at = words.indexOf('#');
            if (at >= 0) {
                own = 0xFF000000 | Integer.parseInt(words.substring(at + 1), 16);
                words = words.substring(0, at).trim();
            }
            out.add(new Emoji(p[0], p[1], words, own));
        }
        return List.copyOf(out);
    }

    private static List<Emoji> art() {
        List<Emoji> out = new ArrayList<>();
        for (String[] a : ART) out.add(new Emoji(a[0], a[1], a[2], 0xFFE8F0EC));
        return List.copyOf(out);
    }

    public static Emoji named(String name) {
        return BY_NAME.get(name);
    }

    /** The emoji behind a sign, also for signs that are only in a favorites list. */
    public static Emoji of(String text) {
        Emoji e = BY_TEXT.get(text);
        return e != null ? e : new Emoji(text, "", "", 0xFFE8F0EC);
    }

    /** Emojis whose name or words match: names that start with the text come first. */
    public static List<Emoji> search(String query) {
        String q = query.trim().replace(":", "").toLowerCase(Locale.ROOT);
        List<Emoji> first = new ArrayList<>(), then = new ArrayList<>();
        for (Emoji e : BY_TEXT.values()) {
            if (e.name.startsWith(q) || e.text.equals(q)) first.add(e);
            else if ((" " + e.words).contains(" " + q) || e.name.contains(q)) then.add(e);
        }
        first.addAll(then);
        return first;
    }
}
