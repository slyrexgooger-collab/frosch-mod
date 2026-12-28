package de.slyrex.frosch.phone;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import de.slyrex.frosch.FroschClient;
import de.slyrex.frosch.FroschConfig;
import de.slyrex.frosch.config.PhoneSettings;
import de.slyrex.frosch.feature.FroschServer;
import net.minecraft.client.Minecraft;

import java.io.ByteArrayOutputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.nio.ByteBuffer;
import java.time.Duration;
import java.util.ArrayDeque;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;

/** The one connection to the Frog-Phone server. Messages are handed on in the game thread, voice and video at once. */
public final class Line {
    public enum State {OFF, CONNECTS, ON, LOST, REFUSED}

    private static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(8)).build();
    /** Seconds before the next try. */
    private static final int[] WAITS = {2, 5, 15, 30, 60};
    private static final long SECOND = 1_000_000_000L;

    private static volatile Wire wire;
    private static volatile State state = State.OFF;
    private static String problem = "";
    private static int tries;
    private static long next;

    private Line() {
    }

    public static State state() {
        return state;
    }

    public static boolean on() {
        return state == State.ON;
    }

    /** Why there is no connection, in plain words. */
    public static String problem() {
        return problem;
    }

    /** Called in every tick: connects when the player wants to be reached, and again when the connection broke. */
    static void tick() {
        PhoneSettings s = FroschConfig.get().phone;
        boolean wanted = s.started && s.online && !s.server.isBlank();
        long now = System.nanoTime();
        Wire w = wire;
        if (!wanted) {
            if (w != null) w.close();
            wire = null;
            state = State.OFF;
            problem = "";
            tries = 0;
            next = 0;
            return;
        }
        if (w == null) {
            if (state != State.REFUSED && now >= next) connect(s.server);
            return;
        }
        if (now - w.heard > 75 * SECOND) lost(w, 0, "");
        else if (state == State.ON && now - w.pinged > 30 * SECOND) {
            w.pinged = now;
            w.send("ping");
        }
    }

    /** Tries again right now. */
    public static void retry() {
        if (wire != null) return;
        state = State.LOST;
        tries = 0;
        next = 0;
    }

    /** Starts over, because something was missed. The server says how everything is right now. */
    static void again() {
        Wire w = wire;
        if (w == null) return;
        wire = null;
        w.close();
        retry();
    }

    private static void connect(String server) {
        state = State.CONNECTS;
        Wire w = new Wire();
        wire = w;
        try {
            // https becomes wss
            URI address = URI.create(server.strip().replaceFirst("^http", "ws").replaceFirst("/+$", "") + "/live");
            HTTP.newWebSocketBuilder().connectTimeout(Duration.ofSeconds(10)).header("User-Agent", "FroschMod").buildAsync(address, w).whenComplete((socket, e) -> {
                if (e != null) lost(w, -1, "");
            });
        } catch (IllegalArgumentException e) {
            lost(w, -1, "The address of the server is wrong.");
        }
    }

    private static void lost(Wire w, int code, String reason) {
        if (wire != w) return;
        wire = null;
        w.close();
        FroschClient.LOG.debug("Frog-Phone: connection closed ({} {})", code, reason);
        state = code == 4001 || code == 4003 ? State.REFUSED : State.LOST;
        problem = switch (code) {
            case 4001 -> "Your phone is open in another game.";
            case 4003 -> "Your account could not be checked. Restart Minecraft and try again.";
            case -1 -> reason.isEmpty() ? "The Frog-Phone server cannot be reached." : reason;
            default -> "The connection was lost.";
        };
        next = System.nanoTime() + WAITS[Math.min(tries++, WAITS.length - 1)] * SECOND;
        Minecraft.getInstance().execute(Phone::offline);
    }

    /** Sends a message. False when there is no connection. */
    static boolean send(JsonObject o) {
        Wire w = wire;
        if (w == null || state != State.ON) return false;
        w.send(o.toString());
        return true;
    }

    /** Sends a piece of a call. */
    static void media(byte[] data) {
        Wire w = wire;
        if (w != null && state == State.ON) w.media(data);
    }

    /** True while the internet of the player is too slow for the next picture. */
    static boolean full() {
        Wire w = wire;
        return w != null && w.full();
    }

    /** True for a while after a picture took long. Then the camera sends small ones. */
    static boolean slow() {
        Wire w = wire;
        return w != null && System.nanoTime() - w.slow < 0;
    }

    private static void got(Wire w, String text) {
        JsonObject o;
        try {
            o = JsonParser.parseString(text).getAsJsonObject();
        } catch (RuntimeException e) {
            return;
        }
        String type = o.has("t") ? o.get("t").getAsString() : "";
        if (type.equals("hi")) {
            JsonObject hello = new JsonObject();
            hello.addProperty("t", "hello");
            FroschServer.signed(hello, "frosch-phone", o.get("n").getAsString(), "").whenComplete((b, e) -> {
                if (e == null) w.send(b.toString());
                else lost(w, -1, e.getCause() instanceof IllegalStateException i ? i.getMessage() : "Your account could not be checked.");
            });
            return;
        }
        Minecraft.getInstance().execute(() -> {
            if (wire != w) return;
            if (type.equals("welcome")) {
                state = State.ON;
                problem = "";
                tries = 0;
                w.pinged = System.nanoTime();
            }
            Phone.receive(type, o);
        });
    }

    /** One connection. Only one thing at a time can be on its way, so the rest waits in a queue. */
    private static final class Wire implements WebSocket.Listener {
        private final ArrayDeque<Object> queue = new ArrayDeque<>();
        /** The next picture of the camera. It goes when nothing else waits, so the voice never has to wait for pictures. */
        private volatile byte[] picture;
        /** The number of the last picture that went, and of the last one the server has got: a ping goes behind every picture and comes back with its number. */
        private int sent, arrived;
        private long gone;
        private boolean noAnswers;
        /** Until then the line counts as slow. */
        private volatile long slow = System.nanoTime();
        /** How many pictures in a row took long. One hitch alone, with up to two pictures on their way, does not make a line slow. */
        private int late;
        private final StringBuilder text = new StringBuilder();
        private final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        private WebSocket socket;
        private boolean busy, closed;
        volatile long heard = System.nanoTime(), pinged = heard;

        @Override
        public void onOpen(WebSocket ws) {
            synchronized (this) {
                socket = ws;
                if (closed) ws.abort();
            }
            ws.request(1);
            pump();
        }

        @Override
        public CompletionStage<?> onText(WebSocket ws, CharSequence part, boolean last) {
            heard = System.nanoTime();
            text.append(part);
            if (last) {
                String s = text.toString();
                text.setLength(0);
                got(this, s);
            }
            ws.request(1);
            return null;
        }

        @Override
        public CompletionStage<?> onBinary(WebSocket ws, ByteBuffer part, boolean last) {
            heard = System.nanoTime();
            byte[] b = new byte[part.remaining()];
            part.get(b);
            bytes.writeBytes(b);
            if (last) {
                byte[] all = bytes.toByteArray();
                bytes.reset();
                try {
                    Calls.media(all);
                } catch (RuntimeException e) {
                    FroschClient.LOG.debug("Frog-Phone: broken piece of a call", e);
                }
            }
            ws.request(1);
            return null;
        }

        @Override
        public CompletionStage<?> onPong(WebSocket ws, ByteBuffer answer) {
            heard = System.nanoTime();
            if (answer.remaining() == 12) synchronized (this) {
                arrived = answer.getInt();
                // shortcut: a line around half the world counts as slow too. Measure the way without a picture when that matters
                late = heard - answer.getLong() > SECOND / 4 ? late + 1 : 0;
                if (late > 2) slow = heard + 10 * SECOND;
            }
            ws.request(1);
            pump();
            return null;
        }

        @Override
        public CompletionStage<?> onClose(WebSocket ws, int code, String reason) {
            lost(this, code, reason);
            return null;
        }

        @Override
        public void onError(WebSocket ws, Throwable error) {
            lost(this, 0, "");
        }

        synchronized void send(String message) {
            queue.add(message);
            pump();
        }

        synchronized void media(byte[] data) {
            if (data[0] == Calls.PICTURE) picture = data;
            else if (queue.size() < 25) queue.add(data);
            pump();
        }

        synchronized boolean full() {
            return picture != null || !room();
        }

        /** The voice cannot overtake a picture that is on its way. So there are never more than two, and only one when the line is slow. */
        private boolean room() {
            // something in between may swallow the pings: then the pictures go without a limit
            if (sent > 0 && arrived == 0 && System.nanoTime() - gone > 10 * SECOND) noAnswers = true;
            return noAnswers || sent - arrived < (System.nanoTime() - slow < 0 ? 1 : 2);
        }

        private synchronized void pump() {
            if (busy || closed || socket == null) return;
            Object o = queue.poll();
            if (o == null && room()) {
                o = picture;
                picture = null;
            }
            if (o == null) return;
            busy = true;
            CompletableFuture<WebSocket> way = o instanceof String s ? socket.sendText(s, true) : socket.sendBinary(ByteBuffer.wrap((byte[]) o), true);
            if (o instanceof byte[] b && b[0] == Calls.PICTURE) {
                gone = System.nanoTime();
                ByteBuffer ping = ByteBuffer.allocate(12).putInt(++sent).putLong(gone).flip();
                way = way.thenCompose(ws -> ws.sendPing(ping));
            }
            way.whenComplete((ws, e) -> {
                synchronized (this) {
                    busy = false;
                }
                if (e != null) lost(this, 0, "");
                else pump();
            });
        }

        synchronized void close() {
            if (closed) return;
            closed = true;
            queue.clear();
            picture = null;
            if (socket == null) return;
            WebSocket ws = socket;
            if (ws.isOutputClosed() || busy) ws.abort();
            else ws.sendClose(WebSocket.NORMAL_CLOSURE, "").whenComplete((s, e) -> ws.abort());
        }
    }
}
