package de.slyrex.frosch.feature;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.zip.CRC32;
import java.util.zip.DataFormatException;
import java.util.zip.Deflater;
import java.util.zip.Inflater;

/**
 * Short texts to copy and send to friends: a design, a HUD, an outfit, a whole profile. They look like
 * "FROG-hud-q1YqVbI..." and hold a small JSON object. What comes back was written by anybody, so
 * whoever uses it has to check every value.
 */
public final class ShareCode {
    /** A share code can never become bigger than this when it is unpacked. */
    private static final int LIMIT = 200_000;
    private static final String START = "FROG-";
    private static final Gson GSON = new Gson();

    private ShareCode() {
    }

    /** kind says what is inside, only small letters: "theme", "hud", "outfit", "profile" ... */
    public static String write(String kind, JsonObject data) {
        byte[] plain = GSON.toJson(data).getBytes(StandardCharsets.UTF_8);
        Deflater d = new Deflater(Deflater.BEST_COMPRESSION, true);
        d.setInput(plain);
        d.finish();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] part = new byte[4096];
        while (!d.finished()) out.write(part, 0, d.deflate(part));
        d.end();
        int sum = sum(plain);
        out.write(sum >> 8);
        out.write(sum);
        return START + kind + "-" + Base64.getUrlEncoder().withoutPadding().encodeToString(out.toByteArray());
    }

    /** What kind of code a text is, or "" when it is none. */
    public static String kind(String code) {
        String s = code.strip();
        int end = s.startsWith(START) ? s.indexOf('-', START.length()) : -1;
        return end < 0 ? "" : s.substring(START.length(), end);
    }

    /** What is inside of a code of this kind, or null when it is broken or something else. */
    public static JsonObject read(String kind, String code) {
        String s = code.strip();
        if (!kind(s).equals(kind)) return null;
        try {
            byte[] all = Base64.getUrlDecoder().decode(s.substring(START.length() + kind.length() + 1));
            if (all.length < 3) return null;
            Inflater i = new Inflater(true);
            i.setInput(all, 0, all.length - 2);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] part = new byte[4096];
            while (!i.finished()) {
                int n = i.inflate(part);
                if (n == 0 && (i.needsInput() || i.needsDictionary()) || out.size() > LIMIT) break;
                out.write(part, 0, n);
            }
            boolean whole = i.finished();
            i.end();
            byte[] plain = out.toByteArray();
            int sum = (all[all.length - 2] & 255) << 8 | all[all.length - 1] & 255;
            return whole && sum == sum(plain) ? GSON.fromJson(new String(plain, StandardCharsets.UTF_8), JsonObject.class) : null;
        } catch (IllegalArgumentException | DataFormatException | com.google.gson.JsonParseException e) {
            return null;
        }
    }

    /** Finds typing mistakes and codes that were cut off. */
    private static int sum(byte[] data) {
        CRC32 crc = new CRC32();
        crc.update(data);
        return (int) (crc.getValue() & 0xFFFF);
    }
}
