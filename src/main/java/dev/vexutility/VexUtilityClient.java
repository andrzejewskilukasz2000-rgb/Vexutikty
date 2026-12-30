package dev.vexutility;

import dev.vexutility.config.ModConfig;
import dev.vexutility.module.HighlighterModule;
import dev.vexutility.module.CosmeticRenderer;
import dev.vexutility.module.PlayerLocatorModule;
import dev.vexutility.module.StarfallRenderer;
import dev.vexutility.screen.VexUtilityScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

public final class VexUtilityClient implements ClientModInitializer {
    public static final String MOD_ID = "vexutility";
    private static KeyMapping openMenuKey;

    @Override
    public void onInitializeClient() {
        ModConfig.load();

        // Disable legacy automated combat toggles from older config files.
        if (ModConfig.autoSwingEnabled || ModConfig.autoCrystalEnabled) {
            ModConfig.autoSwingEnabled = false;
            ModConfig.autoCrystalEnabled = false;
            ModConfig.save();
        }

        HighlighterModule.initialize();
        StarfallRenderer.initialize();
        CosmeticRenderer.initialize();
        PlayerLocatorModule.initialize();
        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.vexutility.open_menu", GLFW.GLFW_KEY_RIGHT_ALT, KeyMapping.Category.MISC
        ));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenuKey.consumeClick()) {
                if (client.screen == null) client.setScreen(new VexUtilityScreen());
            }
            HighlighterModule.tick(client);
            PlayerLocatorModule.tick(client);
        });
    }
}
