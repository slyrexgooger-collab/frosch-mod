package de.slyrex.frosch.feature;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Finds out whether a chat line is a private message, who the other player is and what it says. Every server
 * writes them in its own way, so this looks for the two people and an arrow or a word between them instead of
 * one fixed text. It knows no classes of Minecraft, so it can be tested on its own.
 */
public final class PmReader {
    /** sure = false: the line could also be something else, unless a message to this player was just sent. */
    public record Pm(String name, String text, boolean out, boolean sure) {
    }

    private record Who(String name, boolean self, boolean online, int words) {
    }

    private static final String SMALL_CAPS = "ᴀʙᴄᴅᴇꜰɢʜɪᴊᴋʟᴍɴᴏᴘǫʀꜱᴛᴜᴠᴡxʏᴢ";
    private static final Set<String> SELF = Set.of("me", "you", "mir", "mich", "dir", "dich", "ich", "du", "myself", "yourself",
            "moi", "toi", "vous", "yo", "tú", "tu", "ti", "mí", "mij", "jij", "jou", "ik", "ty", "ja", "tobie", "mnie", "ciebie",
            "я", "ты", "мне", "тебе", "вы", "вам", "ben", "sen", "sana", "bana", "io", "eu", "você", "나", "너", "我", "你");
    private static final Set<String> TAGS = Set.of("msg", "pm", "pn", "dm", "mp", "pv", "private", "privat", "whisper", "whispers", "tell",
            "message", "nachricht", "privatnachricht", "direct", "chat", "from", "to");
    /** Words that stand where a name would be, but are not a player. */
    private static final Set<String> NOBODY = Set.of("all", "alle", "everyone", "everybody", "server", "discord", "staff", "team", "admin",
            "admins", "system", "info", "shop", "vote", "event", "players", "spieler", "news", "help", "hilfe", "website", "web", "link",
            "store", "the", "now", "here", "global", "local", "clan", "party", "guild", "announcement", "broadcast", "warning", "error",
            "vip", "mvp", "owner", "mod", "moderator", "builder", "supporter", "premium", "legend", "member", "helper", "developer", "dev", "manager", "media", "youtuber", "spawn");

    private static final String ARROW = "(?<strong>[-–—]{1,3}>|={1,3}>|[→➜➔➡➤➠⇒⇨➝➞➙➛➧➨➪⟶⟹⮕⇾↣↠⭢⮞⇢⇰↦⤳])|(?<weak>»+|>{1,3}|›+|[▶►▸▹❯❱≫])";
    private static final Pattern ARROWS = Pattern.compile("\\s*(?:" + ARROW + ")\\uFE0F?\\s*");
    /** Between the people and the text. */
    private static final String SEP = "\\s*[:»>›|▸►➤➜→❯┃]+\\s*";
    private static final Pattern END = Pattern.compile("\\s*[:»>›▸►➤➜❯]+\\s*"), WEAK_END = Pattern.compile("\\s*[|┃]\\s*|\\s+[-–—]\\s+");
    private static final Pattern GROUP = Pattern.compile("\\[[^\\]]*\\]|\\([^)]*\\)|\\{[^}]*\\}|<[^>]*>|⟨[^⟩]*⟩|【[^】]*】");
    private static final Pattern NAME = Pattern.compile("[.*~+!-]?[\\p{L}\\p{N}_]{1,20}");
    private static final Pattern PUBLIC = Pattern.compile("^<[^<>→➜➡»-]{1,40}> ");
    /** A player with the rank: brackets may hold anything, the rest may not hold what stands in front of the text. */
    private static final String N = "(?<n>(?:\\[[^\\]]*\\]|\\([^)]*\\)|\\{[^}]*\\}|<[^>]*>|[^\\[({<:»>›|\\])}]){1,40}?)";
    private static final String FROM = "(?:from|von|de|от|od|van)\\s+", TO = "(?:to|an|à|al?|para|do|для|naar)\\s+";
    private static final String IN_BRACKETS = "\\s*[\\])>}]\\s*[:»>|]?\\s*(?<t>.+)$", OPEN = "(?i)^[\\[(<{]\\s*";
    private static final List<Pattern> WORDS_IN = List.of(
            words(N + " (?:whisper(?:s|ed)?|tells?|told|says?|said|messaged?s?|writes?|wrote|sent)(?: to)? (?:you|me)(?: a message)?"),
            words(N + " whispers"),
            words(N + " (?:flüsterte?t?|schreibt|schrieb|sagte?t?) (?:dir|mir)(?: zu)?"),
            words(N + " hat (?:dir|mir) (?:geschrieben|(?:zu)?geflüstert)"),
            words(N + " (?:te susurra|te dice|vous chuchote|te chuchote|vous dit|szepcze do ciebie|fluistert naar je|шепчет вам)"),
            words("(?:message|msg|pm|dm|nachricht|privatnachricht|pn) (?:from|von) " + N), words(FROM + N), Pattern.compile(OPEN + FROM + N + IN_BRACKETS));
    private static final List<Pattern> WORDS_OUT = List.of(
            words("(?:you|i) (?:whisper(?:ed)?|tell|told|say|said|messaged?|write|wrote)(?: to)? " + N),
            words("du (?:flüster(?:s|tes)t|schreibst|schriebst|sagst)(?: an| zu)? " + N + "(?: zu)?"),
            words("du hast " + N + " (?:geschrieben|(?:zu)?geflüstert)"),
            words("(?:message|msg|pm|dm|nachricht|privatnachricht|pn) (?:to|an) " + N));
    private static final List<Pattern> MAYBE_OUT = List.of(words(TO + N), Pattern.compile(OPEN + TO + N + IN_BRACKETS));
    private static final Pattern SHORT_IN = Pattern.compile("^(?:<-+|←|⬅|«+|⇐|⇦|⬇)\\uFE0F?\\s*" + N + SEP + "(?<t>.+)$");
    private static final Pattern SHORT_OUT = Pattern.compile("^(?:-+>|→|➡|➜|⇒|⇨|⬆)\\uFE0F?\\s*" + N + SEP + "(?<t>.+)$");
    private static final Pattern TAGGED = Pattern.compile("(?i)^\\W{0,3}(?:msg|pm|pn|dm|mp|whisper|private?(?: message| chat)?|privatnachricht|direct message|✉)\\s*[\\])}>]?\\s*[:»>|┃•-]*\\s*" + N + SEP + "(?<t>.+)$");

    private static Pattern words(String s) {
        return Pattern.compile("(?i)^" + s + SEP + "(?<t>.+)$", Pattern.UNICODE_CASE);
    }

    private final Predicate<String> own, online;
    private final String raw, line;

    private PmReader(String raw, Predicate<String> own, Predicate<String> online) {
        this.raw = raw;
        this.own = own;
        this.online = online;
        StringBuilder b = new StringBuilder(raw.length());
        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            int small = SMALL_CAPS.indexOf(c);
            // servers use made-up letters for rank pictures
            boolean blank = Character.isSpaceChar(c) || Character.isWhitespace(c) || Character.isSurrogate(c) || c >= '\uE000' && c <= '\uF8FF' || c == '\u200B' || c == '\u200C';
            b.append(small >= 0 ? (char) ('a' + small) : blank ? ' ' : c);
        }
        line = b.toString();
    }

    /**
     * Reads a line without colors.
     *
     * @param own    true for the names of the player
     * @param online true for a name in the tab list
     */
    public static Pm read(String line, Predicate<String> own, Predicate<String> online) {
        if (line.length() < 5 || line.length() > 1200) return null;
        return new PmReader(line, own, online).read();
    }

    private Pm read() {
        int from = 0;
        while (from < line.length() && line.charAt(from) == ' ') from++;
        String s = line.substring(from);
        if (PUBLIC.matcher(s).find()) return null;
        Pm pm = arrow(from);
        if (pm != null) return pm;
        int start = from + tag(s);
        String rest = line.substring(start);
        for (Pattern p : WORDS_IN) if ((pm = person(p.matcher(rest), start, false, 1)) != null) return pm;
        for (Pattern p : WORDS_OUT) if ((pm = person(p.matcher(rest), start, true, 1)) != null) return pm;
        for (Pattern p : MAYBE_OUT) if ((pm = person(p.matcher(rest), start, true, 0)) != null) return pm;
        if ((pm = person(TAGGED.matcher(s), from, false, 1)) != null) return pm;
        if ((pm = person(SHORT_IN.matcher(s), from, false, 0)) != null && pm.sure) return pm;
        return person(SHORT_OUT.matcher(s), from, true, 0);
    }

    /** trust: 1 = a single unknown name is fine, 0 = an unknown name makes it unsure. */
    private Pm person(Matcher m, int offset, boolean out, int trust) {
        if (!m.find()) return null;
        Who who = who(m.group("n"));
        String text = raw.substring(offset + m.start("t")).trim();
        if (who == null || who.self || text.isEmpty()) return null;
        if (!who.online && (who.words > 1 || !known(who.name))) return null;
        return new Pm(who.name, text, out, who.online || trust == 1);
    }

    private static boolean known(String name) {
        String n = name.toLowerCase(Locale.ROOT);
        return n.length() >= 3 && !NOBODY.contains(n) && !SELF.contains(n);
    }

    /** "[Bob -> me] text", "Bob → you: text", "me » Bob » text" and everything like it. */
    private Pm arrow(int from) {
        Matcher m = ARROWS.matcher(line);
        m.region(from, line.length());
        for (int n = 0; n < 5 && m.find() && m.start() - from < 80; n++) {
            boolean strong = m.group("strong") != null;
            String left = line.substring(from, m.start());
            int open = open(left);
            char close = open < 0 ? 0 : close(left.charAt(open));
            if (open >= 0) {
                if (!onlyTags(left.substring(0, open))) continue;
                left = left.substring(open + 1);
            } else left = left.substring(tag(left));
            Who a = who(left);
            if (a == null) continue;

            int b1 = m.end(), b2, text;
            int end = close == 0 ? -1 : closed(close, b1);
            if (end >= 0 && who(line.substring(b1, end)) == null) end = -1;
            if (end >= 0) {
                b2 = end;
                text = end + 1;
                Matcher sep = Pattern.compile("[\\s:»>›|▸►➤➜→❯┃-]*").matcher(line);
                sep.region(text, line.length());
                if (sep.lookingAt()) text = sep.end();
            } else {
                Matcher e = END.matcher(line);
                boolean found = e.find(b1);
                if (!found || who(line.substring(b1, e.start())) == null) {
                    Matcher w = WEAK_END.matcher(line);
                    if (w.find(b1)) {
                        e = w;
                        found = true;
                    }
                }
                if (!found) continue;
                b2 = e.start();
                text = e.end();
            }
            Who b = who(line.substring(b1, b2));
            if (b == null || a.self == b.self || text >= raw.length()) continue;
            // "Bob » you are cool" is normal chat on many servers
            if (!strong && close == 0 && (a.self ? a.words : b.words) > 1) continue;
            Who other = a.self ? b : a;
            if (!other.online && (other.words > (close == 0 ? 1 : 2) || !known(other.name))) continue;
            String said = raw.substring(text).trim();
            if (said.isEmpty()) continue;
            if (close != 0 && end < 0 && said.charAt(said.length() - 1) == close) said = said.substring(0, said.length() - 1).trim();
            return new Pm(other.name, said, a.self, true);
        }
        return null;
    }

    /** Makes a pattern from a line the player explained: where the name stands, and where the message begins. Null if nothing marks the line. */
    public static String learn(String line, int name, int nameEnd, int text) {
        String before = line.substring(0, name), between = line.substring(nameEnd, text);
        if ((before + between).replaceAll("[\\s\\p{L}\\p{N}]", "").isEmpty() && (before + between).trim().length() < 4) return null;
        return "^" + loose(before) + "(?<name>[.*~+]?[\\p{L}\\p{N}_]{1,20})" + loose(between) + "(?<msg>.+)$";
    }

    /** The fixed words of a line. What stands in brackets, like a rank, may be different or missing. */
    private static String loose(String s) {
        StringBuilder b = new StringBuilder();
        Matcher m = GROUP.matcher(s);
        int at = 0;
        for (boolean more = m.find(); ; more = m.find()) {
            for (String w : s.substring(at, more ? m.start() : s.length()).split("(?<=\\s)|(?=\\s)")) b.append(w.isBlank() ? "\\s*" : Pattern.quote(w));
            if (!more) return b.toString();
            char open = s.charAt(m.start());
            b.append("(?:\\").append(open).append("[^\\").append(close(open)).append("]*\\").append(close(open)).append(")?");
            at = m.end();
        }
    }

    /** Where the last bracket begins that is not closed again, or -1. */
    private static int open(String s) {
        for (int i = s.length() - 1, depth = 0; i >= 0; i--) {
            char c = s.charAt(i);
            if ("])}>⟩】".indexOf(c) >= 0) depth++;
            else if (close(c) != 0 && depth-- == 0) return i;
        }
        return -1;
    }

    /** The end of a bracket that was opened before this place, or -1. */
    private int closed(char close, int from) {
        for (int i = from, depth = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (close(c) == close) depth++;
            else if (c == close && depth-- == 0) return i;
        }
        return -1;
    }

    private static char close(char open) {
        return switch (open) {
            case '[' -> ']';
            case '(' -> ')';
            case '{' -> '}';
            case '<' -> '>';
            case '⟨' -> '⟩';
            case '【' -> '】';
            default -> 0;
        };
    }

    private static boolean onlyTags(String s) {
        Matcher m = NAME.matcher(GROUP.matcher(s).replaceAll(" "));
        while (m.find()) if (!TAGS.contains(m.group().toLowerCase(Locale.ROOT))) return false;
        return true;
    }

    /** How long the part in front of the name is: "✉ ", "[MSG] ", "PM | " or a time in brackets. */
    private static int tag(String s) {
        int at = 0;
        while (at < s.length()) {
            char c = s.charAt(at);
            if (close(c) != 0) {
                int end = s.indexOf(close(c), at);
                // a bracket at the very end belongs to the name
                if (end < 0 || end + 1 >= s.length() || !onlyTags(s.substring(at + 1, end)) && !s.substring(at + 1, end).matches("[\\d:. ]+")) break;
                at = end + 1;
                continue;
            }
            if (Character.isLetterOrDigit(c) || c == '_' || c == '.' || c == '*' || c == '~' || c == '+') {
                int end = at;
                while (end < s.length() && (Character.isLetterOrDigit(s.charAt(end)) || s.charAt(end) == '_')) end++;
                String word = s.substring(at, end).toLowerCase(Locale.ROOT);
                // "from" and "to" are read later, together with the name behind them
                if (word.equals("from") || word.equals("to") || !TAGS.contains(word)) break;
                int next = end;
                while (next < s.length() && s.charAt(next) == ' ') next++;
                if (next >= s.length() || ":»>|┃•-".indexOf(s.charAt(next)) < 0) break;
                at = next + 1;
                continue;
            }
            at++;
        }
        return Math.min(at, s.length());
    }

    /** The player in a piece of text like "[VIP] Bob", "Owner ┃ Bob" or "you". Null if it cannot be one. */
    private Who who(String s) {
        String t = s.trim();
        if (t.isEmpty() || t.length() > 60) return null;
        String bare = GROUP.matcher(t).replaceAll(" ").trim();
        if (bare.isEmpty()) bare = t;
        for (int i = 0; i < bare.length(); i++) if (":»>›,;?!\"→➜➡".indexOf(bare.charAt(i)) >= 0) return null;
        List<String> words = new ArrayList<>();
        Matcher m = NAME.matcher(bare);
        while (m.find()) words.add(m.group());
        if (words.isEmpty() || words.size() > 5) return null;
        for (String w : words) if (own.test(w) || own.test(trim(w))) return new Who(w, true, true, words.size());
        for (String w : words) {
            if (online.test(w)) return new Who(w, false, true, words.size());
            if (online.test(trim(w))) return new Who(trim(w), false, true, words.size());
        }
        String last = words.get(words.size() - 1);
        if (SELF.contains(last.toLowerCase(Locale.ROOT))) return new Who(last, true, true, words.size());
        // ranks are written in capital letters or stand apart: "VIP+ Bob", "Owner ┃ Bob"
        int count = 1;
        for (int i = 0; i < words.size() - 1; i++) {
            String w = words.get(i);
            boolean rank = w.equals(w.toUpperCase(Locale.ROOT)) || bare.matches(".*[|┃│•·✦★]\\s*\\Q" + last + "\\E.*");
            if (!rank) count++;
        }
        return new Who(last, false, false, count);
    }

    private static String trim(String w) {
        return w.isEmpty() || Character.isLetterOrDigit(w.charAt(0)) || w.charAt(0) == '_' ? w : w.substring(1);
    }
}
