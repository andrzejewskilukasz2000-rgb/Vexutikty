package dev.vexutility.module;

import dev.vexutility.VexUtilityClient;
import dev.vexutility.config.ModConfig;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;

/** Lightweight, screen-space cosmetic particles. They never affect gameplay or entities. */
public final class CosmeticRenderer {
    private CosmeticRenderer() {}

    public static void initialize() {
        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath(VexUtilityClient.MOD_ID, "cosmetic_sparkles"),
                (graphics, deltaTracker) -> {
                    int style = ModConfig.cosmeticStyle;
                    Minecraft client = Minecraft.getInstance();
                    if (style == 0 || client.level == null || client.player == null) return;
                    int width = client.getWindow().getGuiScaledWidth();
                    int height = client.getWindow().getGuiScaledHeight();
                    long time = Util.getMillis();
                    int count = style == 1 ? 12 : style == 2 ? 20 : 30;
                    int color = style == 1 ? 0xFFD8B5FF : style == 2 ? 0xFF9FE8D8 : 0xFFFFD98A;
                    for (int i = 0; i < count; i++) {
                        long seed = (i + 1L) * 0x9E3779B97F4A7C15L;
                        double xUnit = unit(mix(seed));
                        double yUnit = unit(mix(seed + 31));
                        int x = (int) (xUnit * width);
                        int y = (int) ((yUnit * height + time * (0.012 + (i % 4) * 0.004)) % height);
                        int edge = Math.min(Math.min(x, width - x), Math.min(y, height - y));
                        if (edge > 72) continue;
                        int pulse = (int) (Math.sin(time / 330.0 + i) * 1.5);
                        graphics.fill(x, y, x + 2 + pulse, y + 2 + pulse, color);
                    }
                }
        );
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
