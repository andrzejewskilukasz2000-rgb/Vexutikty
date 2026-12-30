package dev.vexutility.module;

import dev.vexutility.config.ModConfig;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.List;

public final class HighlighterModule {
    private static final List<Player> VISIBLE_PLAYERS = new ArrayList<>();
    private static int refreshCounter;

    private HighlighterModule() {}

    public static void initialize() {
        // 1.21.11 uses the new extraction-based gizmo renderer.
        WorldRenderEvents.END_EXTRACTION.register(context -> submitOutlines());
    }

    public static void tick(Minecraft client) {
        if (!ModConfig.highlighterEnabled || client.level == null || client.player == null) {
            VISIBLE_PLAYERS.clear();
            refreshCounter = 0;
            return;
        }

        // Rebuild the entity snapshot every four ticks, not on every frame.
        if (++refreshCounter % 4 != 0) return;

        VISIBLE_PLAYERS.clear();
        for (Entity entity : client.level.entitiesForRendering()) {
            if (entity instanceof Player player && player != client.player && player.isAlive()) {
                VISIBLE_PLAYERS.add(player);
            }
        }
    }

    private static void submitOutlines() {
        Minecraft client = Minecraft.getInstance();
        if (!ModConfig.highlighterEnabled || client.level == null || client.player == null) {
            return;
        }

        int argb = 0xFF000000 | (ModConfig.highlighterColor & 0xFFFFFF);
        GizmoStyle style = GizmoStyle.stroke(argb, ModConfig.outlineWidth);

        for (Player player : VISIBLE_PLAYERS) {
            if (player.isAlive() && player.level() == client.level) {
                Gizmos.cuboid(player.getBoundingBox().inflate(0.035), style);
            }
        }
    }

    public static void toggle() {
        ModConfig.highlighterEnabled = !ModConfig.highlighterEnabled;
        if (!ModConfig.highlighterEnabled) VISIBLE_PLAYERS.clear();
        ModConfig.save();
    }

    public static void cycleColor() {
        int[] colors = {
                0xB66CFF, // Violet
                0x55D6FF, // Cyan
                0x7CFF9B, // Mint
                0xFF78B7, // Pink
                0xFFD166, // Gold
                0xFFFFFF  // White
        };
        int current = 0;
        for (int i = 0; i < colors.length; i++) {
            if (colors[i] == ModConfig.highlighterColor) current = i;
        }
        ModConfig.highlighterColor = colors[(current + 1) % colors.length];
        ModConfig.save();
    }

    public static String colorName() {
        return switch (ModConfig.highlighterColor) {
            case 0x55D6FF -> "Cyan";
            case 0x7CFF9B -> "Mint";
            case 0xFF78B7 -> "Pink";
            case 0xFFD166 -> "Gold";
            case 0xFFFFFF -> "White";
            default -> "Violet";
        };
    }
}
