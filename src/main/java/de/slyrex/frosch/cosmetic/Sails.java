package de.slyrex.frosch.cosmetic;

import static de.slyrex.frosch.cosmetic.Brush.*;
import static de.slyrex.frosch.cosmetic.Curves.*;

/** The pictures of the wings. Every sign is a pixel; what the letters mean is written at {@link Sail}. */
final class Sails {
    private Sails() {
    }

    /** A single feather. */
    static final Sail QUILL = new Sail(SMOOTH, 1, 2, "", "", new int[0], """
            .a.
            .ab
            aab
            aab
            .b.
            """);

    private static final String BROAD = """
            .........111111111111........
            .........111111111111bbb.....
            ......1111111BBBCBBBCBdbbaaa.
            ......1111111BBCBBBCBBdbbdaaa
            ....11111BBCBBBCBBdddddbbbdaa
            ....11111BBCBBBddddccbbbdbaaa
            ...1111BBCBBBddcccdbbbbadaaa.
            ...1111BBCBBddccbbbdbbaaadaa.
            ..111BBBCBdddccbdbbbbdaaaaaa.
            ..111BBCBBdcccbbbdbbbaadaaa..
            .111BBCBddcbdbbbbdbbaadaaaa..
            .111BBCddccbbdbbbadaaadaaa...
            111BBCdccbdbbbbdbaadaaa.aa...
            111BCddbbbdbbbbdaaadaaa......
            BBCdccdbbbbdbbaaadaaaa.......
            BBddbbdbbbbdbaaaa.aaa........
            dddbbbdbbaadaaaa..aa.........
            bbbdbaadaaadaaaa.............
            bbadaaa.aaa.aaa..............
            aaa.aaa..aa..a...............
            .a...aa......................
            """;

    /** Broad wings of an angel. a = light tips, b, c = darker towards the root, d = lines between the feathers. */
    static final Sail ANGEL = new Sail(SMOOTH, 1, 8, "BACAcb", "", new int[]{13, 21}, BROAD);

    /** The same after a deep fall: torn, and e = embers that still glow at the holes. */
    static final Sail TORN = new Sail(SMOOTH, 1, 9, "BACAcb", "e", new int[]{13, 21}, """
            .........111111111111........
            .........111111111111bb......
            ......1111111BBBCBBBCBdbba...
            ......1111111BBCBBBCBBdbbba..
            ....11111BBCBBBCBBdddddbbbaa.
            ....11111BBCBBBddddccbbe.baa.
            ...1111BBCBBBddcccdbbbb...aa.
            ...1111BBCBBddccbbbdbbaa...a.
            ..111BBBCBdddccbdbbbe.aaa....
            ..111BBCBBdcccbbbdbb...aaa...
            .111BBCBddcbdbbbbdbba...aaa..
            .111BBCddccbbdbbe.baaa...aa..
            111BBCdccbdbbbe...daaa.......
            111BCddbbbdbbb.....aaaa......
            BBCdccdbbe.dbba.....aaa......
            BBddbbdbb..dbaa......aa......
            dddbbbdbe...daaa......a......
            bbbdbae.....daaa.............
            bbadaa.......aaa.............
            ba..aaa.......aa.............
            a....aa........a.............
            ......a......................
            """);

    /** Long, sharp feathers with gaps between them. */
    static final Sail RAVEN = new Sail(SMOOTH, 1, 9, "BACAcbeddb", "", new int[]{15, 22}, """
            ...............1111111bbb......
            ...............1111111bbbaaa...
            ..........11111BBBCBBcbbbaaaa.
            ..........11111BBBCBeddbbbaaa.
            .......11111BBCBBCBBeeebbbb....
            .......11111BCBBBeeeeddbbbaaa..
            .....1111BBCBBBBedccbdcbbbaaaa.
            .....1111BCBBeeeecdbbbbd.aaaa..
            ...1111BBBCBBedccbbdbbbb.......
            ...1111BBCBBeccdbbb..bbaaa.....
            ..1111BBCBeeecbbdbbbb..aaaaa...
            ..1111BCBBeccdbbb.bbaa...aaa...
            .1111BBCeeccbb.bbbb..aaa.......
            .1111BCeecdbbb..bbaa..aaaa.....
            111BBCeecdbbb.bbb..aaa..aa.....
            111BCeecbbb..bbbb..aaaa........
            BBBeecdbbb..bbaa...aaa.........
            eeeccbbb.bbaa...aaa............
            .bbd.bba...aaa....aa...........
            ..ab..aaa...aaa................
            ...aa...aa....aa...............
            ....a....a.....a...............
            """);

    /** Feathers that end in flames. The painter colors them by their place: a = hot, d = lines. */
    static final Sail PHOENIX = new Sail(SMOOTH, 1, 9, "dbcb", "", new int[]{12, 19}, """
            ............................a.
            ..........................baa.
            ....................cbbaaaab..
            ................cccddbbaaabb..
            ..........111111111ccbddaaab..
            ..........111111111bbaaadda...
            .......11111cddcbbddaaaabbaa..
            .......11111cccdcbbaadaaabb...
            .....1111cdcccbdbbaaaddbb.....
            .....1111cccdcbbbdaaaabb......
            ...1111cdcccbdbbaaddaaabbaa...
            ...1111ccdcbbbdaaaaadabba.....
            .1111cdccbdbbaadaaaaab.a......
            .1111cdcbbdbaaaadaaabb........
            111cccdbbadaaaadabbba.........
            111bbbdbaaadaaab.bba..........
            cccdbbdaaaabaabb...a..........
            bbbdaaadaaab.bbba.............
            bbadaaadaabb..ba..............
            aaadaaab.bbb...a..............
            aabbabb...ba..................
            ba...b.....a..................
            .b............................
            """);

    /** The skin of a dragon between long fingers: a to c from light to dark, e = the glowing edge. */
    static final Sail DRAGON = new Sail(GRAIN, 1, 12, "ab", "e", new int[]{13, 22}, """
            ............cccccccc
            ...........ccccbbbbccccccccccce
            ..........ccccbcbbbbbbbbbbbbbce
            .........ccccccccbbbbbbbbbbbe
            ........bccccccccccbbbbbbbbe
            .......bbbcccccbbbccabbbbbbe
            ......bbbbcccccbbbbccabbbbbe
            .....bbbcbbbcabbcabbbccabbbbe
            ....bbbcabbbcabbcabbbbccabbbe
            ...bbbbcabbbcabbcabbbbbccabbbe
            ..bbbbcabbbbcabbccabbbbbccabbe
            .bbbbccabbbbcabbbcabbbbbbccabbe
            bbbbbcabbbbccabbbccabbbbeeeeeee
            bbbbccabbbbccabbbbcabbbe
            bbbbcabbbbbccabbbbccabbe
            bbbccabbbbbccabbbbbcabbe
            .bbcabbbbbbccabbbbbccabe
            .bccabbbbbbccabbbbbccabe
            .bcabbbbbbbccabbbeeccabe
            .bcabbeebbbccabee..eecbe
            .bcee..eeebccaee.....eee
            .be......eecabe
            .e.........ecae
            ............ee
            """);

    /** The shape of the angel wing, filled with the clouds of a nebula. */
    static final Sail GALAXY = new Sail(SMOOTH, 1, 8, "abdc", "", new int[]{13, 21}, nebula(BROAD));

    /** a = bright near the body, b, c = darker, d = veins and border, e, f = spots. */
    static final Sail BUTTERFLY = new Sail(SMOOTH, 0, 14, "ab", "", new int[]{12, 21}, """
            ....................dddddddd
            ................ddeddddddddddd
            ..............dddddddcccccccdd
            ............ddddddccccccccccddd
            ..........dddddcccccccccccddddd
            .........ddddbbcccccccccdcccdd
            ........dddbbbbbccccccccccccdd
            .......dddbbbbbbbccccccccccddd
            ......addbbbbbbbbbccccccccddd
            .....adabbbbbbdbbbbccccccddd
            ....adaabbbbbbbbbbbccccccedd
            ...aaaaaabbbbbbbbbbdccccddd
            ..adaaaaaabbbbbbbbbbbccddd
            ..adaaaaaabbbbbbbbbbbdddd
            .addaaaaaaabbbbbbbdddddd
            .dddddddaadddddddddddd
            .adaaaaaadddddddddddd
            .addaaaaaabdddddddddddd
            ..aadaaaaabbbbbbbbdddddd
            ...aaaaaabbbbbbbbbbbccddd
            ...aaaaabbbbbbbbbbbccccdd
            ....aaadbbbbbbbbbbbccccdf
            .....aaddbbbbbbbbbcdccddd
            ......adddddbbbbbccccddd
            ........ddddddddcccdddf
            ..........dddfdddcdddd
            ..............dddddd
            ................dddd
            ................dddd
            .................dd
            """);

    /** Two leaves: a = veins, b, c = the leaf, d = border. */
    static final Sail LEAVES = new Sail(GRAIN, 0, 12, "ab", "", new int[]{12}, """
            ..............ddcccccccd
            ..........dccbbbaaaaaaaaac
            ........dccbbbbbabaaaaaaac
            .......cbccbbbbbabaaaaabb
            .....dccbccbbbbbabbaabbac
            ....dcccbbbbbbbbaaabbbbbd
            ...dccccbbabbbbbaaccbbbc
            ...cccccbccbcbaacbbbcbc
            ..dcccccbccbbabbcacbbcd
            ..dcccccbcbabcccbbcccc
            .dccccccbbbccccccbbcc
            .ddccccbbbccccbccccc
            .ddccbacccccccccbcc
            .ddbbccccccccccccc
            dcbbcdddcbccccbcd
            dcdddccddccccdd
            dccdddcccdddd
            ddbbccccccbc
            ddcbaccbaabbc
            .dcccabcbbbbbd
            .dcbccbabbbbac
            .dcccccbababbb
            ..dcccccbaaaaac
            ..dcccccbbaaaac
            ...dcbbcabbaaab
            .....cbcbbbbbaa
            ......ddcbbbbaad
            .........ddcddd
            """);

    /** Long shards: a = edges, b, c = darker sides. */
    static final Sail ICE = new Sail(SMOOTH, 1, 13, "", "", new int[]{13}, """
            .............aa
            ............aa
            ......a....aab.........a
            .....aa..aaabb.....aaaa
            .....abaaaabb...aaaaaa
            ....aabaaabcb.aaaaabb
            ...aabbaabcbaaaaabbb
            ...aacaabcbaaaabccb
            ...abbabcbaaabcccbaaaaaaaaaaaa
            ...acabcbaabcccbaaaaaaaaaaaaa
            ..abbbcaabbccbaaaaaaaaabbbb
            ..abbcbbbccaaaabaabbbcbbba
            ..bbbbbccaabbbbbccccccbb
            ..abbbbbbbbccccccbbb
            ..aabbccccbbbaaaaaaa
            .aaabbbbbbaaaaaaaaaaaaa
            ..aabbccccccbbbbbbaaaaaaaa
            ..aabbba...cccccccccbbbbaaa
            ..bbbbcbaaa.....bbbbbbb
            ..cacaaccbaaaa
            ..cbbcaabccbaaaa
            ...cabbaa.cccaaaa
            ...caacbaaa.ccbaaa
            ...cbaacbaa..bccbaaa
            ...bcaabcaaa...bbbbaa
            ....caa.ccaa........aa
            ....bba..bbaa
            .....ba...bba
            ......a.....aa
            """);

    /** The wing of a fairy: a = rim, b = thin skin, c = veins. */
    static final Sail GAUZE = new Sail(SMOOTH, 0, 4, "", "", new int[0], """
            ........aaaaaaaaaa
            ....aaaabbbbcbbbbbaaa
            ..aabbbbcbbbbcbbbbbbbaa
            aabccccccccccccccccbbbba
            aabbbbbcbbbbcbbbbcbbbbba
            ..aabbbbcbbbbcbbbbbbbaa
            ....aaaabbbbbbbbbbaaa
            ........aaaaaaaaaa
            """);

    /** The short wing of a bee. */
    static final Sail BEE = new Sail(SMOOTH, 0, 3, "", "", new int[0], """
            ....aaaaaaa
            ..aabbbcbbbaa
            .abccccccccbba
            aabbbbcbbbcbba
            .aabbbbbcbbba
            ...aaaaaaaaa
            """);

    /** Soft wings like petals: a = bright rim, b, c = see-through skin, d = heart of light. */
    static final Sail ALLAY = new Sail(SMOOTH, 0, 7, "", "", new int[]{9}, """
            ............aaaaaa
            .........aaabbbbbaa
            ......aaabbbbbbbbba
            ....aabbbbbccccbbba
            ..aabbbbccccccbbbaa
            .abbbbcccddccbbbba
            abbddddddcccbbbaa
            .abbbdddccccbbba
            ..aabbbccccbbbba
            ....aabbbccccbbba
            ......abbbcccbbba
            ......aabbbccbbba
            .......abbbbbbbaa
            ........aabbbbaa
            ..........aaaa
            """);

    /**
     * Fills the shape of another picture with clouds: a to d from bright to dark, e = the edge at the top, f = stars.
     */
    private static String nebula(String shape) {
        String[] rows = shape.split("\n");
        StringBuilder out = new StringBuilder();
        for (int y = 0; y < rows.length; y++) {
            for (int x = 0; x < rows[y].length(); x++) {
                if (rows[y].charAt(x) == '.') {
                    out.append('.');
                    continue;
                }
                boolean edge = y == 0 || x >= rows[y - 1].length() || rows[y - 1].charAt(x) == '.';
                int row = (int) (y / 4.5f);
                float cloud = lerp(noise(x / 5f, row * 7 + 3), noise(x / 5f, row * 7 + 10), smooth(y / 4.5f - row));
                out.append(edge ? 'e' : rnd(x * 37 + y * 101) > 0.96f ? 'f' : (char) ('a' + Math.min(3, (int) (cloud * 4.2f))));
            }
            out.append('\n');
        }
        return out.toString();
    }
}
