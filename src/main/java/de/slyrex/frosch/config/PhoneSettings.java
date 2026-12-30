package de.slyrex.frosch.config;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Settings of the Frog-Phone. Messages, calls and notes have their own file, see phone.Store. */
public final class PhoneSettings {
    /** The player read what goes over the server and wants to be reached. Before that nothing is sent. */
    public boolean started = false;
    /** False = airplane mode. */
    public boolean online = true;
    public boolean hideOnline = false;
    /** Do not disturb: nothing rings and nothing pops up. */
    public boolean quiet = false;
    /** Tells friends when their messages were read. */
    public boolean receipts = true;
    public String server = "https://frosch-phone.slyrexgooger.workers.dev";

    // ---------- how it looks; the numbers are places in the lists of phone.Style ----------
    public int frame = 0;
    public int cover = 0;
    /** The own buddy sits on top of the phone. */
    public boolean buddyOnTop = true;
    public String wallpaper = "night";
    public int icons = 0;
    public int tint = 0;
    public boolean light = false;
    /** 0 = right, 1 = middle, 2 = left. */
    public int side = 0;
    /** In percent of the height of the screen. */
    public int size = 88;
    /** What the battery shows: 0 = health, 1 = food, 2 = always full. */
    public int battery = 0;
    /** Apps on the home screen in the player's order; new ones come last. */
    public List<String> order = new ArrayList<>();
    public List<String> dock = new ArrayList<>(List.of("phone", "messages", "frogtime", "games"));
    public boolean widgets = true;
    /** It stays on the screen, smaller, when the player starts to walk. */
    public boolean walk = true;

    // ---------- sounds ----------
    public int ringtone = 0;
    public int tone = 0;
    public int volume = 70;
    /** Volume of the music app. */
    public int music = 60;

    // ---------- calls ----------
    /** Names of the devices, empty = the one of the computer. */
    public String microphone = "";
    public String speaker = "";
    public int microphoneLevel = 100;
    public int callVolume = 100;
    /** How much louder than the noise of the room a voice has to be before it is sent, 0 = everything. */
    public int gate = 25;
    public boolean pushToTalk = false;
    /** 0 = saves data, 1 = normal, 2 = sharp. */
    public int quality = 1;
    /** Shows the picture of a video call while playing. */
    public boolean callPicture = true;
    /** Account id -> how loud this person is in calls, in percent. */
    public Map<String, Integer> loudness = new LinkedHashMap<>();
}
