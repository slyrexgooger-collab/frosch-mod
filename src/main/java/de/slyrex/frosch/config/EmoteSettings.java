package de.slyrex.frosch.config;

/** Emotes, see the page "Emotes". The words are ids of cosmetic.Emote. */
public final class EmoteSettings {
    /** What lies in the wheel, starting at the top and going to the right. */
    public String[] wheel = {"wave", "highfive", "groove", "hug", "ribbit", "rps", "sit", "heart"};
    /** The camera shows the player from the front while they make an emote. */
    public boolean camera = true;
    /** The others with the mod see the own emotes, and the player sees theirs. */
    public boolean share = true, others = true;
    public boolean sound = true;
}
