package dev.vexutility.module;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.vexutility.config.ModConfig;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

public final class HighlighterModule {
    private static final List<Player> VISIBLE_PLAYERS = new ArrayList<>();
    private static int refreshCounter;

    private HighlighterModule() {}

    public static void initialize() {
        WorldRenderEvents.AFTER_ENTITIES.register(HighlighterModule::render);
    }

    public static void tick(Minecraft client) {
        if (!ModConfig.highlighterEnabled || client.level == null || client.player == null) {
            VISIBLE_PLAYERS.clear();
            return;
        }

        // Refresh the snapshot a few times per second instead of scanning every frame.
        if (++refreshCounter % 4 != 0) return;

        VISIBLE_PLAYERS.clear();
        for (Entity entity : client.level.entitiesForRendering()) {
            if (entity instanceof Player player && player != client.player && player.isAlive()) {
                VISIBLE_PLAYERS.add(player);
            }
        }
    }

    private static void render(WorldRenderContext context) {
        Minecraft client = Minecraft.getInstance();
        if (!ModConfig.highlighterEnabled || client.level == null || client.player == null || VISIBLE_PLAYERS.isEmpty()) {
            return;
        }

        int color = ModConfig.highlighterColor;
        float red = ((color >> 16) & 0xFF) / 255.0F;
        float green = ((color >> 8) & 0xFF) / 255.0F;
        float blue = (color & 0xFF) / 255.0F;

        Vec3 camera = client.gameRenderer.getMainCamera().getPosition();
        PoseStack matrices = context.matrices();
        MultiBufferSource buffers = context.consumers();

        matrices.pushPose();
        matrices.translate(-camera.x, -camera.y, -camera.z);
        var lines = buffers.getBuffer(RenderType.lines());

        for (Player player : VISIBLE_PLAYERS) {
            if (!player.isAlive() || player.level() != client.level) continue;
            AABB box = player.getBoundingBox().inflate(0.035);
            LevelRenderer.renderLineBox(matrices, lines, box, red, green, blue, 1.0F);
        }

        matrices.popPose();
    }

    public static void toggle() {
        ModConfig.highlighterEnabled = !ModConfig.highlighterEnabled;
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
