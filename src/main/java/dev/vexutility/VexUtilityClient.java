package dev.vexutility;

import dev.vexutility.config.ModConfig;
import dev.vexutility.module.HighlighterModule;
import dev.vexutility.screen.VexUtilityScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import org.lwjgl.glfw.GLFW;

public final class VexUtilityClient implements ClientModInitializer {
    public static final String MOD_ID = "vexutility";
    private static KeyMapping openMenuKey;

    @Override
    public void onInitializeClient() {
        ModConfig.load();
        HighlighterModule.initialize();

        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.vexutility.open_menu",
                GLFW.GLFW_KEY_RIGHT_ALT,
                KeyMapping.Category.MISC
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenuKey.consumeClick()) {
                if (client.screen == null) {
                    client.setScreen(new VexUtilityScreen());
                }
            }
            HighlighterModule.tick(client);
        });
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
