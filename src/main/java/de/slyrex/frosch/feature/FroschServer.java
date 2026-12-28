package de.slyrex.frosch.feature;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import de.slyrex.frosch.FroschConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.ProfileKeyPair;
import net.minecraft.world.entity.player.ProfilePublicKey;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.Signature;
import java.time.Duration;
import java.util.Base64;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

/** Talks to the Frosch server, which keeps the votes on players and what everybody wears. */
public final class FroschServer {
    private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
    /** Where the chat key of the player comes from. */
    private static Supplier<CompletableFuture<Optional<ProfileKeyPair>>> keys = () -> Minecraft.getInstance().getProfileKeyPairManager().prepareKeyPair();

    private FroschServer() {
    }

    /** False if the address was taken out of the settings. */
    public static boolean isSet() {
        return !FroschConfig.get().froschServer.isBlank();
    }

    /** The own account, 32 letters without dashes. */
    public static String myUuid() {
        return Minecraft.getInstance().getUser().getProfileId().toString().replace("-", "");
    }

    public static CompletableFuture<JsonObject> get(String path) {
        return send(request(path).GET());
    }

    /** Sends something in the name of the player. */
    public static CompletableFuture<JsonObject> post(String path, JsonObject body, String kind, String what, String more) {
        return signed(body, kind, what, more).thenCompose(b -> send(request(path).header("content-type", "application/json").POST(HttpRequest.BodyPublishers.ofString(b.toString()))));
    }

    /**
     * Adds the proof that something really comes from the player. It is signed with the player's Mojang chat key, so
     * that nobody can do it for somebody else: what is signed is "kind|uuid|what|time" and then more.
     */
    public static CompletableFuture<JsonObject> signed(JsonObject body, String kind, String what, String more) {
        return keys.get().thenApply(pair -> {
            if (pair.isEmpty()) throw new IllegalStateException("No Mojang chat key. This needs a Microsoft account with chat on.");
            sign(body, pair.get(), kind, what, more);
            return body;
        });
    }

    private static HttpRequest.Builder request(String path) {
        return HttpRequest.newBuilder(URI.create(FroschConfig.get().froschServer + path)).timeout(Duration.ofSeconds(10)).header("User-Agent", "FroschMod");
    }

    private static CompletableFuture<JsonObject> send(HttpRequest.Builder request) {
        return HTTP.sendAsync(request.build(), HttpResponse.BodyHandlers.ofString()).thenApply(res -> {
            JsonObject o;
            try {
                o = JsonParser.parseString(res.body()).getAsJsonObject();
            } catch (RuntimeException e) {
                throw new IllegalStateException("The Frosch server is not ready yet (" + res.statusCode() + ").");
            }
            if (o.has("ok") && o.get("ok").getAsBoolean()) return o;
            String reason = o.has("reason") ? o.get("reason").getAsString() : "error " + res.statusCode();
            throw new IllegalStateException(switch (reason) {
                case "not_found" -> "This is not set up on the server yet.";
                case "not_verified" -> "Your account could not be checked. Restart Minecraft and try again.";
                case "slow_down" -> "That was too often. Try again later.";
                default -> "Server: " + reason.replace('_', ' ');
            });
        });
    }

    private static void sign(JsonObject body, ProfileKeyPair pair, String kind, String what, String more) {
        try {
            ProfilePublicKey.Data data = pair.publicKey().data();
            String uuid = myUuid();
            long time = System.currentTimeMillis();
            Signature sig = Signature.getInstance("SHA256withRSA");
            sig.initSign(pair.privateKey());
            sig.update((kind + "|" + uuid + "|" + what + "|" + time + more).getBytes(StandardCharsets.UTF_8));
            Base64.Encoder b64 = Base64.getEncoder();
            body.addProperty("uuid", uuid);
            body.addProperty("time", time);
            body.addProperty("expiresAt", data.expiresAt().toEpochMilli());
            body.addProperty("key", b64.encodeToString(data.key().getEncoded()));
            body.addProperty("keySig", b64.encodeToString(data.keySignature()));
            body.addProperty("sig", b64.encodeToString(sig.sign()));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Could not sign this with your chat key.", e);
        }
    }
}
