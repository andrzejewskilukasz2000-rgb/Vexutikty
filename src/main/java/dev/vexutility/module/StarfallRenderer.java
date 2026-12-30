package dev.vexutility.module;

import dev.vexutility.VexUtilityClient;
import dev.vexutility.config.ModConfig;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;

public final class StarfallRenderer {
    private static final int MAX_STARS = 100;

    private StarfallRenderer() {}

    public static void initialize() {
        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath(VexUtilityClient.MOD_ID, "starfall"),
                (graphics, deltaTracker) -> {
                    Minecraft client = Minecraft.getInstance();
                    if (!ModConfig.starfallEnabled || client.level == null || client.player == null) return;
                    renderStars(graphics, client.getWindow().getGuiScaledWidth(),
                            client.getWindow().getGuiScaledHeight(),
                            ModConfig.starfallDensity, Util.getMillis(), 0.72F);
                }
        );
    }

    public static void renderMenuStars(GuiGraphics graphics, int width, int height) {
        if (!ModConfig.starfallEnabled) return;
        renderStars(graphics, width, height, Math.max(12, ModConfig.starfallDensity / 2),
                Util.getMillis(), 0.34F);
    }

    private static void renderStars(GuiGraphics graphics, int width, int height,
                                    int density, long time, float alphaScale) {
        int count = Math.max(0, Math.min(MAX_STARS, density));
        if (count == 0 || width < 1 || height < 1) return;

        double seconds = time / 1000.0;
        int skyHeight = Math.max(1, (int) (height * 0.82));

        for (int i = 0; i < count; i++) {
            long seed = mix(i + 0x51A7L);
            double baseX = unit(seed) * width;
            double speed = 0.12 + unit(mix(seed)) * 0.24;
            double phase = unit(mix(seed + 91)) * skyHeight;
            double travel = (seconds * (18.0 + speed * 42.0) + phase) % (skyHeight + 20.0);
            int y = (int) travel - 10;
            int x = (int) ((baseX + travel * (0.10 + speed * 0.22)) % width);
            int length = 2 + (int) (unit(mix(seed + 17)) * 4.0);
            int alpha = Math.max(35, Math.min(210,
                    (int) ((95 + unit(mix(seed + 33)) * 105) * alphaScale)));
            int color = (alpha << 24) | (i % 5 == 0 ? 0xE8D8FF : 0xC5B6FF);

            // A tiny glow and a short falling streak, kept deliberately subtle.
            graphics.fill(x, y, x + 1, y + length, color);
            graphics.fill(Math.max(0, x - 1), y + 1, Math.min(width, x + 2), y + 2,
                    ((alpha / 3) << 24) | 0xB77AFF);
            if (i % 7 == 0) {
                graphics.fill(x - 1, y + length, x + 2, y + length + 1,
                        ((alpha / 2) << 24) | 0xE7D7FF);
            }
        }
    }

    private static long mix(long value) {
        value ^= value >>> 30;
        value *= 0xbf58476d1ce4e5b9L;
        value ^= value >>> 27;
        value *= 0x94d049bb133111ebL;
        return value ^ (value >>> 31);
    }

    private static double unit(long value) {
        return (value >>> 11) * 0x1.0p-53;
    }
}
