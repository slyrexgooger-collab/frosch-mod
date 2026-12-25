package de.slyrex.frosch.feature;

import de.slyrex.frosch.FroschClient;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Things that happen to the player. Whoever wants to react (the buddy, tasks, statistics, the HUD)
 * listens here, so the features do not have to know each other. Everything runs on the game thread.
 */
public final class Moments {
    public enum Moment {
        /** Came into a world or server; the text is its name. */
        JOIN,
        LEAVE,
        /** Another dimension; the text is its name. */
        DIMENSION,
        /** An own hit counted. */
        HIT,
        CRIT,
        /** The player has beaten another player; the text is the name. */
        KILL,
        /** Somebody or something hurt the player. */
        HURT,
        /** The own health is low (6 or less), once until it is better again. */
        LOW_HEALTH,
        /** An own totem was used. */
        TOTEM,
        DEATH,
        RESPAWN,
        /** A private message; the text is the name of the sender. */
        MESSAGE,
        /** The own name was written in the chat. */
        MENTION,
        /** A timer rings; the text is its name. */
        TIMER,
        /** The player ate something, or drank a potion. */
        EAT,
        LEVEL_UP,
        SCREENSHOT,
        /** The player changed the outfit in the wardrobe. */
        OUTFIT,
        /** A task or goal is done; the text is its name. */
        TASK,
        /** A new record in one of the small games; the text is the game. */
        RECORD,
        /** The buddy was petted, or got something to eat. */
        PET,
        FED
    }

    public interface Listener {
        void happened(Moment moment, String text);
    }

    private static final List<Listener> LISTENERS = new CopyOnWriteArrayList<>();

    private Moments() {
    }

    public static void listen(Listener l) {
        LISTENERS.add(l);
    }

    public static void happened(Moment moment) {
        happened(moment, "");
    }

    public static void happened(Moment moment, String text) {
        for (Listener l : LISTENERS) {
            try {
                l.happened(moment, text);
            } catch (RuntimeException e) {
                FroschClient.LOG.warn("Nobody may stumble over {}", moment, e);
            }
        }
    }
}
