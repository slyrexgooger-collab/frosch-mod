package de.ringsmp.frosch.feature;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import de.ringsmp.frosch.Giveaway;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.ProfileKeyPair;
import net.minecraft.world.entity.player.ProfilePublicKey;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.Signature;
import java.time.Duration;
import java.util.Base64;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

/**
 * Scammer check: players vote others up (trustworthy) or down (scammer) on the Frosch server.
 * A vote is signed with the player's Mojang chat key, so nobody can vote in someone else's name.
 */
public final class Reputation {
    /** Votes for one name; mine is -1, 0 or 1. */
    public record Result(String name, int up, int down, int mine) {
    }

    private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();

    private Reputation() {
    }

    public static boolean validName(String name) {
        return name.matches("[A-Za-z0-9_]{3,16}");
    }

    private static String myUuid() {
        return Minecraft.getInstance().getUser().getProfileId().toString().replace("-", "");
    }

    public static CompletableFuture<Result> lookup(String name) {
        String url = Giveaway.serverBase() + "/rep?name=" + URLEncoder.encode(name, StandardCharsets.UTF_8) + "&voter=" + myUuid();
        HttpRequest req = HttpRequest.newBuilder(URI.create(url)).timeout(Duration.ofSeconds(10))
                .header("User-Agent", "FroschMod").GET().build();
        return HTTP.sendAsync(req, HttpResponse.BodyHandlers.ofString()).thenApply(Reputation::parse);
    }

    public static CompletableFuture<Result> vote(String name, int vote) {
        return Minecraft.getInstance().getProfileKeyPairManager().prepareKeyPair().thenCompose(keys -> {
            Optional<ProfileKeyPair> pair = keys;
            if (pair.isEmpty()) throw new IllegalStateException("No Mojang chat key. Voting needs a Microsoft account with chat on.");
            try {
                ProfilePublicKey.Data data = pair.get().publicKey().data();
                String uuid = myUuid();
                long time = System.currentTimeMillis();
                Signature sig = Signature.getInstance("SHA256withRSA");
                sig.initSign(pair.get().privateKey());
                sig.update(("frosch-vote|" + uuid + "|" + name.toLowerCase(Locale.ROOT) + "|" + vote + "|" + time)
                        .getBytes(StandardCharsets.UTF_8));
                Base64.Encoder b64 = Base64.getEncoder();
                JsonObject body = new JsonObject();
                body.addProperty("target", name);
                body.addProperty("vote", vote);
                body.addProperty("uuid", uuid);
                body.addProperty("time", time);
                body.addProperty("expiresAt", data.expiresAt().toEpochMilli());
                body.addProperty("key", b64.encodeToString(data.key().getEncoded()));
                body.addProperty("keySig", b64.encodeToString(data.keySignature()));
                body.addProperty("sig", b64.encodeToString(sig.sign()));
                HttpRequest req = HttpRequest.newBuilder(URI.create(Giveaway.serverBase() + "/rep/vote"))
                        .timeout(Duration.ofSeconds(10)).header("User-Agent", "FroschMod")
                        .header("content-type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(body.toString())).build();
                return HTTP.sendAsync(req, HttpResponse.BodyHandlers.ofString()).thenApply(Reputation::parse);
            } catch (java.security.GeneralSecurityException e) {
                throw new IllegalStateException("Could not sign the vote.", e);
            }
        });
    }

    private static Result parse(HttpResponse<String> res) {
        JsonObject o = JsonParser.parseString(res.body()).getAsJsonObject();
        if (!o.has("ok") || !o.get("ok").getAsBoolean()) {
            String reason = o.has("reason") ? o.get("reason").getAsString() : "error " + res.statusCode();
            throw new IllegalStateException(reason.equals("not_verified")
                    ? "Your account could not be checked. Restart Minecraft and try again." : "Server: " + reason.replace('_', ' '));
        }
        return new Result(o.get("name").getAsString(), o.get("up").getAsInt(), o.get("down").getAsInt(),
                o.has("mine") ? o.get("mine").getAsInt() : 0);
    }
}
