package de.slyrex.frosch.ui;

/** The lily pads at the bottom of the menu. */
public enum Tab {
    HOME("Home", "", Icon.HOME),
    LOOKS("Looks", "Textures, colors, capes and effects", Icon.BRUSH),
    PVP("PvP", "HUD, crosshair, keys and kits", Icon.SWORD),
    CHAT("Chat", "Messages, emojis and player check", Icon.CHAT),
    TOOLS("Tools", "Calculator, places, timers, gallery and more", Icon.TOOLS),
    PLAY("Play", "Your buddy, tasks, statistics and small games", Icon.GAMEPAD),
    SETTINGS("Settings", "Design, profiles, keys and performance", Icon.SLIDERS);

    public final String title, sub;
    public final Icon icon;

    Tab(String title, String sub, Icon icon) {
        this.title = title;
        this.sub = sub;
        this.icon = icon;
    }
}
