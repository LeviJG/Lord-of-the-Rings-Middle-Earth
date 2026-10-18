package net.blueskiez77.lord_of_the_rings__middle_earth.client.gui;

import com.terraformersmc.modmenu.api.ModMenuApi;
import com.terraformersmc.modmenu.gui.ModsScreen;

import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.screens.Screen;

/**
 * Mod Menu's part in the main menu: its Mods button, as the right half of the Realms button. Mod
 * Menu's classes are touched only from here, and this class only when Mod Menu is installed
 * ({@link LOTRMainMenuScreen#MOD_MENU_LOADED}): loading it verifies its references to Mod Menu.
 */
final class LOTRModMenuCompat {

    private LOTRModMenuCompat() {
    }

    static Component modsButtonText() {
        return ModMenuApi.createModsButtonText();
    }

    static Screen modsScreen(Screen parent) {
        return new ModsScreen(parent);
    }
}
