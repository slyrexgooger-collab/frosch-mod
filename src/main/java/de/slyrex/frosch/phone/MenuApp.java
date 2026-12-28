package de.slyrex.frosch.phone;

import de.slyrex.frosch.ui.FroschScreen;

/** Opens the menu of the mod. */
final class MenuApp extends App {
    @Override
    void draw() {
        PhoneScreen.home();
        mc().execute(() -> mc().gui.setScreen(new FroschScreen()));
    }
}
