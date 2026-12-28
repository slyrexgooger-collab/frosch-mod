package de.slyrex.frosch.feature;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.ui.CoinLook;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Things that only a code unlocks. The mod does not know the codes, only their checksums. */
public final class Secrets {
    /** A new secret is one more line here, with the checksum of its code. */
    public enum Secret {
        COINS("Coins", "Everything is made of gold and coins.", "7b9b91ad014bddbaaa5885625c7a7302");

        public final String title, about;
        private final String sum;

        Secret(String title, String about, String sum) {
            this.title = title;
            this.about = about;
            this.sum = sum;
        }
    }

    private Secrets() {
    }

    /** The found secrets: true = it is switched on. */
    private static Map<String, Boolean> all() {
        return FroschConfig.get().secrets;
    }

    /** Capital letters and spaces do not matter. Returns what the code opens, or null. */
    public static Secret enter(String code) {
        String sum = sum(code.toLowerCase(Locale.ROOT).replace("€", "euro").replaceAll("[^a-z0-9]", ""));
        for (Secret s : Secret.values()) {
            if (!s.sum.equals(sum)) continue;
            set(s, true);
            return s;
        }
        return null;
    }

    /** It takes many rounds, so that nobody can simply try all words. */
    private static String sum(String code) {
        if (code.isEmpty()) return "";
        try {
            PBEKeySpec spec = new PBEKeySpec(code.toCharArray(), "Frosch Mod secrets".getBytes(StandardCharsets.UTF_8), 60_000, 128);
            return HexFormat.of().formatHex(SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded());
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }

    public static boolean has(Secret s) {
        return all().containsKey(s.name());
    }

    public static boolean on(Secret s) {
        return Boolean.TRUE.equals(all().get(s.name()));
    }

    public static void set(Secret s, boolean on) {
        all().put(s.name(), on);
        if (s == Secret.COINS) CoinLook.set(on);
        FroschConfig.save();
    }

    public static List<Secret> found() {
        List<Secret> out = new ArrayList<>();
        for (Secret s : Secret.values()) if (has(s)) out.add(s);
        return out;
    }

    public static int count() {
        return found().size();
    }
}
