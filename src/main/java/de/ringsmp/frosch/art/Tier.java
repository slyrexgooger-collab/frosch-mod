package de.ringsmp.frosch.art;

/**
 * The seven tool tiers. Every tier has a material ramp (o outline, d dark, m mid, l light,
 * h highlight) and its own accent (a dark, A light) that designs use for gems and trims,
 * so the tiers differ by more than their color.
 */
public enum Tier {
    WOODEN("wooden", 0x3B2413, 0x6A4221, 0x936132, 0xBC8A4E, 0xE2BD7C, 0x3F7A26, 0x86C94E),
    STONE("stone", 0x24252B, 0x4A4C54, 0x6D6F78, 0x9599A3, 0xC7CAD1, 0x3E5A73, 0x86AACB),
    COPPER("copper", 0x45200F, 0x8A3E22, 0xC4683B, 0xEB9361, 0xFFCAA2, 0x23806A, 0x63D4B2),
    IRON("iron", 0x353943, 0x78808C, 0xACB3BD, 0xD8DDE4, 0xFFFFFF, 0xA81F2B, 0xF0525C),
    GOLDEN("golden", 0x5A3405, 0xA86E0C, 0xE2A721, 0xFFD84D, 0xFFF5B5, 0x2357C2, 0x74AAFF),
    DIAMOND("diamond", 0x0A3540, 0x147F8B, 0x2CC7C3, 0x86EFE5, 0xE0FFFB, 0x178F4A, 0x63F096),
    NETHERITE("netherite", 0x110D0F, 0x2B2326, 0x45393D, 0x655658, 0x908183, 0xC0801A, 0xFFD25E);

    public final String file;
    public final Pal pal;

    Tier(String file, int o, int d, int m, int l, int h, int a, int aLight) {
        this.file = file;
        this.pal = Pal.of("o", o, "d", d, "m", m, "l", l, "h", h, "a", a, "A", aLight);
    }
}
