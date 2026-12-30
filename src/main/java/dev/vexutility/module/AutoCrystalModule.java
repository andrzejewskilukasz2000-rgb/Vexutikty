package dev.vexutility.module;

import dev.vexutility.config.ModConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.EntityHitResult;

/**
 * Singleplayer-only crystal helper. It uses Minecraft's normal client input
 * methods rather than constructing interaction packets itself.
 */
public final class AutoCrystalModule {
    private static double rateAccumulator;

    private AutoCrystalModule() {}

    public static void toggle() {
        ModConfig.autoCrystalEnabled = !ModConfig.autoCrystalEnabled;
        rateAccumulator = 0.0D;
        ModConfig.save();
    }

    public static void setRate(int rate) {
        ModConfig.autoCrystalRate = Math.max(1, Math.min(20, rate));
        ModConfig.save();
    }

    public static void tick(Minecraft client) {
        if (ModConfig.autoCrystalEnabled && client.player != null && client.level != null
                && !client.hasSingleplayerServer()) {
            ModConfig.autoCrystalEnabled = false;
            rateAccumulator = 0.0D;
            ModConfig.save();
            return;
        }
        if (!ModConfig.autoCrystalEnabled || client.player == null || client.level == null
                || client.screen != null || !client.hasSingleplayerServer()
                || !client.options.keyUse.isDown()
                || !client.player.getMainHandItem().is(Items.END_CRYSTAL)) {
            rateAccumulator = 0.0D;
            return;
        }

        rateAccumulator += ModConfig.autoCrystalRate / 20.0D;
        if (rateAccumulator < 1.0D) return;
        rateAccumulator -= 1.0D;

        // Only attack when the crosshair is actually over an End Crystal.
        if (client.hitResult instanceof EntityHitResult hit
                && hit.getEntity() instanceof EndCrystal) {
            client.startAttack();
        }

        // Vanilla handles the normal item-use path and placement validation.
        client.startUseItem();
    }
}
