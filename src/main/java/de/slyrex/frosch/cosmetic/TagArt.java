package de.slyrex.frosch.cosmetic;

import de.slyrex.frosch.feature.Secrets;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static de.slyrex.frosch.cosmetic.Curves.*;

/**
 * The signs behind a name, the small pictures in front of it, and the titles above it. One unit is one
 * dot of the letters; 0, 0 is the middle of the line, and the letters are in the plane z = 0.
 */
public final class TagArt {
    /** Lowest and highest point of a normal sign. */
    static final float LOW = -6.5f, HIGH = 5.5f;
    /** Room for a small picture in front of the name, with the gap behind it: three spaces of the game's font. */
    static final String ROOM = "   ";
    private static final float ICON = 9;

    private interface Painter {
        /** l and r are the ends of the sign. */
        void paint(Brush b, float l, float r, Tag look, float t);
    }

    /** side: how far it reaches out to the left and right of the letters. top: how high it is, so that the title stands above it. */
    public record Plate(String id, String title, float side, float top, boolean moves, Painter painter) {
    }

    /** A small picture: rows of letters, a is the first color. */
    public record Picture(String id, String title, String[] rows, int... colors) {
        float w() {
            return rows[0].length();
        }

        float h() {
            return rows.length;
        }
    }

    private static final String[] MOON = {"..aa", ".ab.", ".ab.", "..aa"};
    private static final String[] HEART = {".aa...aa.", "acaa.aaaa", "acaaaaaab", "aaaaaaaab", ".aaaaaab.", "..aaaab..", "...aab...", "....b...."};
    private static final String[] COIN = {"..aaaa..", ".abbbba.", "abdbbdba", "abbbbbba", "adbbbbda", "abddddba", ".abbbba.", "..aaaa.."};
    private static final String[] BANANA = {"..........dd", "..........bb", ".........cab", ".........cab", "........caab", "........caab", ".......caab.", "......caaab.", "d...ccaaab..", "dccaaaaab...", ".baaaabb....", "..bbbb......"};
    private static final String[] RED_FROG = {".aa...aa....", "aeda.aeda...", "aaaaaaaaa...", "aaaaaaaaa...", "abbbbbbfcccg", "aaaaaaaaa...", ".ccccccc....", "..ccccc....."};
    private static final String[] SHEEP = {"..aaaaaa..", ".aacaaaaa.", "daaddddaad", "dadddddddd", ".aedddeda.", ".adddddda.", ".bbdffdbb.", "..bbbbbb..", "..ff..ff.."};
    private static final Map<String, Plate> PLATES = new LinkedHashMap<>();
    private static final Map<String, Picture> PICTURES = new LinkedHashMap<>();
    /** Like signs and pictures, the last ones belong to the secrets. id, text. */
    private static final String[][] TITLES = {{"friend", "Frog friend"}, {"king", "Pond king"}, {"boss", "The boss"}, {"crystal", "Crystal master"}, {"builder", "Master builder"}, {"explorer", "Explorer"},
            {"fighter", "Fighter"}, {"owl", "Night owl"}, {"sleepy", "Always sleepy"}, {"lucky", "Lucky one"}, {"farmer", "Farmer"}, {"redstone", "Redstone brain"}, {"painter", "Artist"},
            {"streamer", "Streamer"}, {"afk", "Away for a moment"}, {"rich", "Coin lord"}, {"banana", "Top banana"}, {"smoke", "Cool frog"}, {"sheep", "SASE"}};

    static {
        plate("none", "No sign", 1, HIGH - 1, false, (b, l, r, look, t) -> {
        });
        plate("soft", "Dark box", 4, HIGH, false, (b, l, r, look, t) -> {
            body(b, l, r, 0xC0101417);
            fade(b, l + 1, r - 1, LOW, LOW + 1, 0.2f, look);
        });
        plate("frame", "Frame", 5, HIGH + 1, false, (b, l, r, look, t) -> {
            body(b, l, r, 0xD00D1013);
            fade(b, l + 1, r - 1, HIGH, HIGH + 1, 0.2f, look);
            fade(b, l + 1, r - 1, LOW - 1, LOW, 0.2f, look);
            flat(b, l - 1, LOW + 1, l, HIGH - 1, 0.2f, look.first());
            flat(b, r, LOW + 1, r + 1, HIGH - 1, 0.2f, look.second());
            flat(b, l, LOW, l + 1, LOW + 1, 0.25f, look.first());
            flat(b, l, HIGH - 1, l + 1, HIGH, 0.25f, look.first());
            flat(b, r - 1, LOW, r, LOW + 1, 0.25f, look.second());
            flat(b, r - 1, HIGH - 1, r, HIGH, 0.25f, look.second());
        });
        plate("line", "Line", 2, HIGH, true, (b, l, r, look, t) -> {
            int n = 14;
            float at = fract(t * 0.3f) * 1.6f - 0.3f;
            for (int i = 0; i < n; i++) {
                float a = i / (float) n, end = (i + 1f) / n;
                flat(b, lerp(l, r, a), LOW + 0.2f, lerp(l, r, end), LOW + 1.6f, 0, mix(mix(look.first(), look.second(), a), 0xFFFFFF, 0.8f * clamp(1 - 5 * Math.abs(a - at))));
            }
        });
        plate("ribbon", "Ribbon", 5, HIGH, false, (b, l, r, look, t) -> {
            int main = shade(look.first(), 0.55f), deep = shade(look.first(), 0.3f), light = shade(look.first(), 0.8f);
            for (int s = -1; s <= 1; s += 2) {
                float e = s < 0 ? l : r;
                // the ends lie behind the band and a bit lower
                for (int i = 0; i < 9; i++) {
                    float y = LOW - 2 + i, in = 3 - Math.abs(i - 4) * 0.75f;
                    span(b, e - s * 2, e + s * (7 - Math.max(0, in)), y, y + 1, -1.4f, shade(look.first(), 0.42f));
                }
                span(b, e - s * 2, e, LOW - 2, LOW, -1, deep);
            }
            flat(b, l, LOW, r, HIGH, 0, main);
            flat(b, l, HIGH - 1, r, HIGH, 0.2f, light);
            flat(b, l, LOW, r, LOW + 1, 0.2f, deep);
        });
        plate("wood", "Wooden sign", 5, HIGH + 1, false, (b, l, r, look, t) -> {
            flat(b, l, 0, r, HIGH + 1, 0, 0x9A6B3C);
            flat(b, l + 1, LOW - 1, r - 1, -0.7f, 0, 0x8A5D32);
            flat(b, l, -0.7f, r, 0, -0.3f, 0x4E3218);
            for (int i = 0; i < 7; i++) {
                float y = i % 2 == 0 ? 1.5f + i * 0.6f : LOW + i * 0.7f, x = lerp(l + 2, r - 10, rnd(i + 5));
                flat(b, x, y, x + 5 + 4 * rnd(i), y + 0.5f, 0.15f, 0x7A5029);
            }
            flat(b, l, HIGH + 0.3f, r, HIGH + 1, 0.2f, 0xB98650);
            for (float x : new float[]{l + 1, r - 2}) for (float y : new float[]{HIGH - 0.8f, LOW + 0.2f}) flat(b, x, y, x + 1, y + 1, 0.3f, 0xC9CED6);
        });
        plate("gold", "Gold", 6, HIGH + 1, true, (b, l, r, look, t) -> {
            metal(b, l, r, t, 0xF2B632, 0xFFE9A0, 0xA86E12, 0xFFF7D0);
        });
        plate("steel", "Netherite", 6, HIGH + 1, true, (b, l, r, look, t) -> {
            metal(b, l, r, t, 0x3A3640, 0x6D6674, 0x1C1A20, 0x9A93A3);
        });
        plate("lily", "Lily pad", 8, HIGH + 1, false, (b, l, r, look, t) -> {
            int[] in = {5, 3, 2, 1, 0, 0, 0, 0, 0, 1, 2, 3, 5};
            for (int i = 0; i < in.length; i++) {
                float y = LOW - 0.5f + i;
                flat(b, l + in[i], y, r - in[i], y + 1, 0, i < 2 ? 0x1F6B3C : i > 10 ? 0x59C27A : 0x2F8A4C);
            }
            for (int i = 0; i < 5; i++) {
                float x = lerp(l + 6, r - 6, (i + 0.5f) / 5);
                flat(b, x, LOW + 1, x + 0.6f, HIGH - 1, 0.15f, 0x3FA15F);
            }
            b.push().move(r - 1, HIGH - 0.5f, 0.4f).size(1, 1, 0.3f);
            Props.flower(b, 2.1f, 6, 0xF9A8D4, 0xFFE27A);
            b.pop();
        });
        plate("cloud", "Cloud", 7, HIGH + 3, true, (b, l, r, look, t) -> {
            float w = r - l;
            int n = Math.max(3, Math.round(w / 9));
            flat(b, l, LOW + 1, r, HIGH - 1, 0, 0xF4F8FC);
            flat(b, l + 2, LOW, r - 2, LOW + 1, 0, 0xC9D8E8);
            for (int i = 0; i < n; i++) {
                float x = l + 1 + (w - 2) * i / n, up = 1 + 1.6f * rnd(i * 3 + 1) + 0.5f * wave(t + i, 0.25f), bw = (w - 2) / n;
                flat(b, x, HIGH - 1, x + bw - 0.6f, HIGH + up, -0.1f, 0xFFFFFF);
            }
        });
        plate("hearts", "Hearts", 6, HIGH + 1, true, (b, l, r, look, t) -> {
            body(b, l, r, 0xFFC03A6C);
            flat(b, l + 1, HIGH - 1, r - 1, HIGH, 0.2f, 0xF48FB5);
            for (int s = -1; s <= 1; s += 2) {
                float size = 1 + 0.14f * Math.max(0, wave(t, 1.1f));
                b.push().move(s < 0 ? l : r, s < 0 ? HIGH - 1 : LOW + 1, 0).turnZ(s * 14).pixels(HEART, -4.5f * size, -4 * size, 0.5f, size, 0, 0xFF7FAE, 0xE05A8C, 0xFFD6E4).pop();
            }
        });
        plate("lava", "Magma", 6, HIGH + 1, true, (b, l, r, look, t) -> {
            body(b, l, r, 0xFF2A1512);
            int[] hot = {0x8A2A0C, 0xE2581A, 0xFFB23A};
            float w = r - l;
            int n = Math.round(w / 3.2f);
            for (int i = 0; i < n; i++) {
                float x = l + 1 + (w - 2) * i / n, end = l + 1 + (w - 2) * (i + 1) / n;
                flat(b, x, LOW, end, LOW + 0.8f + 1.4f * noise(i * 0.7f + t * 0.9f, 3), 0.2f, ramp(hot, noise(i * 0.5f - t * 0.8f, 7)));
                flat(b, x, HIGH - 0.8f, end, HIGH, 0.2f, ramp(hot, 0.7f * noise(i * 0.5f + t * 0.6f, 11)));
            }
        });
        plate("crystal", "Crystals", 7, HIGH + 2, false, (b, l, r, look, t) -> {
            body(b, l, r, 0xE03A1F66);
            flat(b, l + 1, HIGH - 1, r - 1, HIGH, 0.2f, 0xB57BEE);
            for (int s = -1; s <= 1; s += 2) {
                float e = s < 0 ? l : r;
                shard(b, e, LOW + 1, 11, s * -12, 0xA678F0);
                shard(b, e + s * 2.5f, LOW, 8, s * -34, 0x8A55DA);
                shard(b, e - s * 2.4f, LOW, 7, s * 10, 0xC9A2FF);
            }
        });
        plate("night", "Night sky", 6, HIGH + 1, true, (b, l, r, look, t) -> {
            body(b, l, r, 0xFF101B3A);
            flat(b, l + 1, LOW, r - 1, LOW + 2.5f, 0.1f, 0x1C2C58);
            for (int i = 0; i < 10; i++) {
                float x = lerp(l + 1.5f, r - 2, rnd(i * 5 + 2)), y = lerp(LOW + 1, HIGH - 1.5f, rnd(i * 7 + 1));
                flat(b, x, y, x + 0.8f, y + 0.8f, 0.2f, mix(0x35487E, 0xFFFFFF, 0.5f + 0.5f * wave(t + i * 0.7f, 0.5f)));
            }
            b.pixels(MOON, r - 5, HIGH - 5, 0.4f, 1, 0, 0xFFF3C0, 0xE2D08A);
        });
        plate("neon", "Neon", 5, HIGH + 1, true, (b, l, r, look, t) -> {
            // a lamp that is a little broken
            float on = fract(t * 0.23f) > 0.95f && fract(t * 9) > 0.5f ? 0.35f : 1;
            body(b, l, r, 0xB0080A12);
            for (int i = 0; i < 2; i++) {
                int c = shade(i == 0 ? look.first() : look.second(), on * (0.86f + 0.14f * wave(t, 0.7f)));
                float y = i == 0 ? HIGH : LOW - 1;
                flat(b, l + 1, y, r - 1, y + 1, 0.2f, c);
                flat(b, l + 1, i == 0 ? y - 1 : y + 1, r - 1, i == 0 ? y : y + 2, 0.1f, 0x50000000 | c);
                flat(b, i == 0 ? l - 1 : r, LOW + 1, i == 0 ? l : r + 1, HIGH - 1, 0.2f, c);
            }
        });
        plate("coins", "Coins", 9, HIGH + 1, true, (b, l, r, look, t) -> {
            body(b, l, r, 0xFF12100A);
            for (float x = l + 1; x < r - 1; x += 2) {
                int c = ((int) Math.floor((x - l) / 2) & 1) == 0 ? 0xFFE61F : 0xD79A00;
                flat(b, x, HIGH, Math.min(r - 1, x + 2), HIGH + 1, 0.2f, c);
                flat(b, x, LOW - 1, Math.min(r - 1, x + 2), LOW, 0.2f, shade(c, 0.8f));
            }
            for (int s = -1; s <= 1; s += 2) coin(b, s < 0 ? l : r, -0.5f, 5.5f, t * 1.3f + s);
        });
        plate("bananas", "Bananas", 9, HIGH + 1, true, (b, l, r, look, t) -> {
            body(b, l, r, 0xFFFFDC3A);
            flat(b, l + 1, HIGH - 0.8f, r - 1, HIGH, 0.1f, 0xFFF3A0);
            flat(b, l + 1, LOW, r - 1, LOW + 1, 0.1f, 0xDDA21C);
            // brown spots, the riper the better
            for (int i = 0; i < 9; i++) {
                float x = lerp(l + 6, r - 7, rnd(i * 5 + 4)), y = i % 2 == 0 ? HIGH - 1.8f : LOW + 0.4f;
                flat(b, x, y, x + 1 + rnd(i) * 1.4f, y + 0.8f, 0.2f, 0xA06A22);
            }
            for (int s = -1; s <= 1; s += 2) {
                b.push().move(s < 0 ? l : r, -0.5f, 0.6f).turnZ(s * 14 + 9 * wave(t + s * 0.3f, 0.4f));
                b.pixels(BANANA, -6, -6, 0, 1, 0, 0xFFDC32, 0xE0A81C, 0xFFF6B0, 0x6B4420).pop();
            }
        });

        plate("smoke", "Red frog", 9, HIGH + 1, true, (b, l, r, look, t) -> {
            body(b, l, r, 0xFF450008);
            flat(b, l + 1, HIGH, r - 1, HIGH + 1, 0.1f, 0xE6E6CC);
            flat(b, l + 1, LOW - 1, r - 1, LOW, 0.1f, 0xB98A84);
            // smoke rises from the cigarette
            for (int i = 0; i < 4; i++) {
                float p = fract(t * 0.3f + i / 4f), s = 0.6f + p, x = r + 5.5f + wave(p + i * 0.3f, 1), y = 1 + 9 * p;
                flat(b, x - s, y - s, x + s, y + s, 0.3f, (int) (200 * (1 - p)) << 24 | 0xDCD6D0);
            }
            b.push().move(r, -0.5f, 0.6f).pixels(RED_FROG, -5, -4, 0, 1, 0, 0xC4303A, 0x6A0C16, 0xE6E6CC, 0x3A0206, 0xFFA79E, 0xE0924A, mix(0xD8401A, 0xFFC04A, 0.5f + 0.5f * wave(t, 0.5f))).pop();
        });
        plate("sheep", "Blue sheep", 9, HIGH + 1, true, (b, l, r, look, t) -> {
            body(b, l, r, 0xFF9CE6F5);
            // curls of wool
            for (float x = l + 1.5f; x < r - 3; x += 4) {
                flat(b, x, HIGH, x + 2.5f, HIGH + 1, 0.1f, 0xE2FAFF);
                flat(b, x, LOW - 1, x + 2.5f, LOW, 0.1f, 0x3FB4CE);
            }
            for (int s = -1; s <= 1; s += 2) {
                b.push().move(s < 0 ? l : r, -0.5f + 0.8f * Math.max(0, wave(t + s * 0.25f, 0.6f)), 0.6f);
                b.pixels(SHEEP, -5, -4.5f, 0, 1, 0, 0x8FE0F2, 0x3FB4CE, 0xE2FAFF, 0xFFC68C, 0x14323A, 0xE0703F).pop();
            }
        });

        picture("frog", "Frog", new String[]{".aa...aa.", "aeda.aeda", "aaaaaaaaa", "aaaaaaaaa", "abaaaaaba", "aabbbbbaa", ".ccccccc.", "..ccccc.."}, 0x3DDC84, 0x1E8C4E, 0xB8F5C8, 0x0B1A10, 0xFFFFFF);
        picture("heart", "Heart", HEART, 0xFF4D6A, 0xB81F3E, 0xFFC2CD);
        picture("star", "Star", new String[]{"....a....", "...aca...", "...aca...", "aaacccaaa", ".accccca.", "..accca..", "..accca..", ".aaa.aaa.", ".a.....a."}, 0xFFC52E, 0xB57F12, 0xFFE98A);
        picture("crown", "Crown", new String[]{"a...a...a", "a..aca..a", "aa.aca.aa", "acaacaaca", "aaaaaaaaa", "adaeadaea", "bbbbbbbbb"}, 0xFFC93C, 0xB9820F, 0xFFF0A8, 0xE5384F, 0x4AA8FF);
        picture("sword", "Sword", new String[]{".......aa", "......aca", ".....aca.", "....aca..", "b..aca...", "bbaca....", ".bbb.....", ".dbbb....", "d..bb...."}, 0x7FE8E0, 0x2E6F6A, 0xE3FFFC, 0x8A5D32);
        picture("crystal", "Crystal", new String[]{"...a...", "..aca..", ".accba.", "acccbba", "acccbba", "acccbba", ".accba.", "..aba..", "...a..."}, 0x8A3FD1, 0xC98BFF, 0xF3DDFF);
        picture("flame", "Flame", new String[]{"...a...", "..aa...", "..aaa..", ".aabaa.", "aabbbaa", "aabcbaa", "abcccba", ".bcccb.", "..ccc.."}, 0xE2491A, 0xFF9A2E, 0xFFE58A);
        picture("flake", "Snowflake", new String[]{"....a....", ".a..a..a.", "..a.a.a..", "...aca...", "aaaccaaaa", "...aca...", "..a.a.a..", ".a..a..a.", "....a...."}, 0x9ADFFF, 0x4AA8D8, 0xFFFFFF);
        picture("moon", "Moon", new String[]{"..aaaa..", ".aab....", "aab.....", "aab.....", "aab.....", "aaab...a", ".aaaaaa.", "..aaaa.."}, 0xFFF0B0, 0xD9BE6A);
        picture("sun", "Sun", new String[]{"....a....", ".a.....a.", "...bbb...", "..bcccb..", "a.bcccb.a", "..bcccb..", "...bbb...", ".a.....a.", "....a...."}, 0xFF9E2C, 0xFFC93C, 0xFFF0A8);
        picture("flower", "Flower", new String[]{"...aaa...", "...aca...", ".aaaaaaa.", "aaabbbaaa", "acabbbaca", "aaabbbaaa", ".aaaaaaa.", "...aca...", "...aaa..."}, 0xF07FB0, 0xFFD34D, 0xFFD3E6);
        picture("skull", "Skull", new String[]{".aaaaaaa.", "aaaaaaaaa", "addaaadda", "addaaadda", "aaaadaaaa", ".aaaaaaa.", "..ababa..", "..ababa.."}, 0xEDEFF2, 0x8E96A3, 0xFFFFFF, 0x16191E);
        picture("bolt", "Lightning", new String[]{"...aaaa", "..aaab.", ".aaab..", "aaaaaab", "..aaab.", "..aab..", ".aab...", ".ab....", "a......"}, 0xFFE03A, 0xE09A10);
        picture("note", "Music", new String[]{"...aaaaa", "...aaaaa", "...a...a", "...a...a", "...a...a", ".aaa.aaa", ".aaa.aaa"}, 0x5EEAD4);
        picture("gem", "Diamond", new String[]{".ccaaabb.", "ccaaaaabb", "caaaaaaab", ".aaaaaab.", "..aaaab..", "...aab...", "....b...."}, 0x4FE0E8, 0x1F98B0, 0xD9FDFF);
        picture("paw", "Paw", new String[]{"..aa.aa..", "..aa.aa..", "a.......a", "aa.aaa.aa", "...aaa...", "..aaaaa..", ".aaaaaaa.", "..aa.aa.."}, 0xF2C79A);
        picture("creeper", "Creeper", new String[]{"aabaaaab", "abaaabaa", "addaadda", "addaadda", "aaaddaaa", "baddddaa", "aaddddab", "aadaadaa"}, 0x5DBB4F, 0x8FDB78, 0xFFFFFF, 0x0E1A0C);
        picture("totem", "Totem", new String[]{".aaaaaa.", ".adaada.", "aaabbaaa", "acaaaaca", "b.aaaa.b", "..abba..", "..aaaa..", "..b..b.."}, 0xFFD75E, 0xB07A1C, 0xFFF3B8, 0x2FB463);
        picture("pearl", "Pearl", new String[]{"..aaaa..", ".abbbba.", "abccbbba", "abcbbbba", "abbbbbba", "abbbbaba", ".abbaba.", "..aaaa.."}, 0x0C4A45, 0x2A9A8A, 0xBDFFF0);
        picture("mushroom", "Mushroom", new String[]{"..aaaaa..", ".aeaaaea.", "aaaaeaaaa", "aeaaaaaea", "bbbbbbbbb", "..ceeec..", "...eee...", "...eec..."}, 0xE2362E, 0xA01F1A, 0xC9B79A, 0, 0xF6EBD8);
        picture("coin", "Coin", new String[]{"..aaaaa..", ".acbbbba.", "acbbbbbba", "abbdbdbba", "abbbbbbba", "abdbbbdba", ".abdddba.", "..aaaaa.."}, 0xE2A800, 0xFFD021, 0xFFF7B8, 0x3E9A14);
        picture("banana", "Banana", BANANA, 0xFFDC32, 0xE0A81C, 0xFFF6B0, 0x6B4420);
        picture("redfrog", "Red frog", RED_FROG, 0xC4303A, 0x6A0C16, 0xE6E6CC, 0x3A0206, 0xFFA79E, 0xE0924A, 0xFF8A2C);
        picture("sheep", "Sheep", SHEEP, 0x8FE0F2, 0x3FB4CE, 0xE2FAFF, 0xFFC68C, 0x14323A, 0xE0703F);
    }

    private TagArt() {
    }

    private static void plate(String id, String title, float side, float top, boolean moves, Painter p) {
        PLATES.put(id, new Plate(id, title, side, top, moves, p));
    }

    private static void picture(String id, String title, String[] rows, int... colors) {
        PICTURES.put(id, new Picture(id, title, rows, colors));
    }

    // ---------- what there is ----------

    public static Plate plate(String id) {
        return PLATES.getOrDefault(id, PLATES.get("none"));
    }

    /** Null for none, or for one this version does not know. */
    public static Picture picture(String id) {
        return PICTURES.get(id);
    }

    /** The text of a title, or "". */
    public static String title(String id) {
        for (String[] t : TITLES) if (t[0].equals(id)) return t[1];
        return "";
    }

    public static List<Plate> plates() {
        return Secrets.open(List.copyOf(PLATES.values()));
    }

    public static List<Picture> pictures() {
        return Secrets.open(List.copyOf(PICTURES.values()));
    }

    /** Pairs of id and text. */
    public static List<String[]> titles() {
        return Secrets.open(List.of(TITLES));
    }

    // ---------- painting ----------

    /** The sign and the picture for a name that is this wide, together with the room for the picture. */
    public static void paint(Brush b, Tag look, float width, float t) {
        Plate p = plate(look.plate());
        Picture i = picture(look.icon());
        b.skin(Brush.SMOOTH);
        p.painter.paint(b, -width / 2 - p.side, width / 2 + p.side, look, t);
        b.skin(Brush.SMOOTH);
        if (i != null) b.pixels(i.rows, -width / 2 + (ICON - i.w()) / 2, -0.5f - i.h() / 2, 0, 1, 0, i.colors);
    }

    /** A flat piece of a sign. up: which one lies on top. */
    private static void flat(Brush b, float x1, float y1, float x2, float y2, float up, int color) {
        if (x2 > x1 && y2 > y1) b.rect(x1, y1, -1.6f + up, x2 - x1, y2 - y1, color);
    }

    private static void span(Brush b, float x1, float x2, float y1, float y2, float up, int color) {
        flat(b, Math.min(x1, x2), y1, Math.max(x1, x2), y2, up, color);
    }

    /** A box without its corners. */
    private static void body(Brush b, float l, float r, int color) {
        flat(b, l + 1, LOW, r - 1, HIGH, 0, color);
        flat(b, l, LOW + 1, l + 1, HIGH - 1, 0, color);
        flat(b, r - 1, LOW + 1, r, HIGH - 1, 0, color);
    }

    /** A stripe that goes from the first color to the second one. */
    private static void fade(Brush b, float x1, float x2, float y1, float y2, float up, Tag look) {
        int n = look.first() == look.second() ? 1 : 10;
        for (int i = 0; i < n; i++) flat(b, lerp(x1, x2, i / (float) n), y1, lerp(x1, x2, (i + 1f) / n), y2, up, mix(look.first(), look.second(), (i + 0.5f) / n));
    }

    /** A plate of metal with four rivets, and a shine that runs over it. */
    private static void metal(Brush b, float l, float r, float t, int main, int light, int dark, int shine) {
        b.skin(Brush.METAL);
        flat(b, l + 1, LOW - 1, r - 1, HIGH + 1, 0, main);
        flat(b, l, LOW, l + 1, HIGH, 0, main);
        flat(b, r - 1, LOW, r, HIGH, 0, main);
        b.skin(Brush.SMOOTH);
        flat(b, l + 1, HIGH, r - 1, HIGH + 1, 0.2f, light);
        flat(b, l + 1, LOW - 1, r - 1, LOW, 0.2f, dark);
        flat(b, l, LOW, l + 1, HIGH, 0.2f, light);
        flat(b, r - 1, LOW, r, HIGH, 0.2f, dark);
        for (float x : new float[]{l + 1.6f, r - 2.8f}) for (float y : new float[]{HIGH - 1.8f, LOW + 0.6f}) flat(b, x, y, x + 1.2f, y + 1.2f, 0.25f, dark);
        float at = lerp(l - 20, r + 90, fract(t * 0.21f));
        for (int i = 0; i < 12; i++) {
            float x = at + i * 0.6f;
            flat(b, Math.max(l + 1, x), LOW + i, Math.min(r - 1, x + 4), LOW + i + 1, 0.15f, 0x66000000 | shine);
        }
    }

    private static void shard(Brush b, float x, float y, float high, float lean, int color) {
        b.push().move(x, y, 0.4f).turnZ(lean);
        b.rect(-1.5f, 0, 0, 1.5f, high * 0.75f, color).rect(0, 0, 0, 1.5f, high * 0.75f, shade(color, 0.7f));
        b.rect(-0.8f, high * 0.75f, 0, 0.8f, high * 0.25f, mix(color, 0xFFFFFF, 0.4f)).rect(0, high * 0.75f, 0, 0.8f, high * 0.18f, color);
        b.pop();
    }

    /** A coin that turns; only its width changes, so it stays flat like the sign. */
    private static void coin(Brush b, float x, float y, float r, float angle) {
        float k = Math.max(0.1f, Math.abs((float) Math.cos(angle))), s = r / 4;
        b.push().move(x, y, 0).size(k, 1, 1).pixels(COIN, -r, -r, 0.5f, s, 0, 0xE2A800, 0xFFD021, 0xFFF7B8, 0x3E9A14).pop();
    }
}
