package dev.vexutility.module;

import dev.vexutility.VexUtilityClient;
import dev.vexutility.config.ModConfig;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Singleplayer-only visual locator. It never changes player input or gameplay. */
public final class PlayerLocatorModule {
    private static final List<Player> TARGETS = new ArrayList<>();
    private static final int COLOR = 0xFFB77AFF;

    private PlayerLocatorModule() {
    }

    public static void initialize() {
        WorldRenderEvents.END_EXTRACTION.register(context -> renderLines());
        HudElementRegistry.addLast(
                Identifier.fromNamespaceAndPath(VexUtilityClient.MOD_ID, "player_locator_hud"),
                (graphics, deltaTracker) -> renderDistances(graphics)
        );
    }

    public static void tick(Minecraft client) {
        TARGETS.clear();

        // This is the singleplayer gate: no local integrated server means no locator.
        if (!ModConfig.playerLocatorEnabled
                || client.level == null
                || client.player == null
                || !client.hasSingleplayerServer()) {
            return;
        }

        for (Entity entity : client.level.entitiesForRendering()) {
            if (entity instanceof Player player && player != client.player && player.isAlive()) {
                TARGETS.add(player);
            }
        }
    }

    private static boolean active(Minecraft client) {
        return ModConfig.playerLocatorEnabled
                && client.level != null
                && client.player != null
                && client.hasSingleplayerServer();
    }

    private static void renderLines() {
        Minecraft client = Minecraft.getInstance();
        if (!active(client)) {
            return;
        }

        Vec3 start = client.player.getEyePosition();
        for (Player target : TARGETS) {
            if (target.isAlive() && target.level() == client.level) {
                Vec3 end = target.getBoundingBox().getCenter();
                Gizmos.line(start, end, COLOR, 1.5F);
            }
        }
    }

    private static void renderDistances(net.minecraft.client.gui.GuiGraphics graphics) {
        Minecraft client = Minecraft.getInstance();
        if (!active(client) || TARGETS.isEmpty()) {
            return;
        }

        int y = 8;
        graphics.drawString(client.font, "VEX PLAYER LOCATOR", 8, y, COLOR, true);
        y += 12;

        int shown = 0;
        for (Player target : TARGETS) {
            if (!target.isAlive() || target.level() != client.level) {
                continue;
            }

            double distance = client.player.distanceTo(target);
            String label = target.getName().getString() + "  "
                    + String.format(Locale.ROOT, "%.1f m", distance);
            graphics.drawString(client.font, label, 8, y, 0xFFEDE5F5, true);
            y += 11;

            if (++shown >= 8) {
                break;
            }
        }
    }

    public static void toggle() {
        ModConfig.playerLocatorEnabled = !ModConfig.playerLocatorEnabled;
        TARGETS.clear();
        ModConfig.save();
    }
}
