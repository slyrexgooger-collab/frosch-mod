package de.slyrex.frosch.feature;

import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.ui.SecretLook;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.IntStream;

/** Things that only a code unlocks. The mod does not know the codes, only their checksums. */
public final class Secrets {
    /** A new secret comes last, with the checksum of its code. Lists of looks end with one entry for each of them, in the same order; see {@link #open}. */
    public enum Secret {
        COINS("Coins", "Everything is made of gold and coins.", "7b9b91ad014bddbaaa5885625c7a7302"),
        BANANAS("Bananas", "Everything is made of bananas.", "6b46d700cd6980d9316e8df8587eb0f9"),
        SMOKE("Red frog", "Everything is dark red, and a red frog comes along.", "3346bd69a76ac83d0006cfc8fd6c54ef"),
        SHEEP("Blue sheep", "Everything is light blue, and a blue sheep comes along.", "1564710d1c6fa452a807528bb22fd4e9");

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
        // there is only one design at a time
        if (on) for (Secret o : Secret.values()) if (o != s && on(o)) set(o, false);
        all().put(s.name(), on);
        SecretLook.set(s, on);
        FroschConfig.save();
    }

    /** The places in a list with this many looks that the player can pick. The last ones belong to the secrets. */
    public static int[] open(int all) {
        Secret[] secrets = Secret.values();
        int free = all - secrets.length;
        return IntStream.range(0, all).filter(i -> i < free || has(secrets[i - free])).toArray();
    }

    /** What the player can pick out of a list whose last things belong to the secrets. */
    public static <T> List<T> open(List<T> all) {
        return IntStream.of(open(all.size())).mapToObj(all::get).toList();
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
