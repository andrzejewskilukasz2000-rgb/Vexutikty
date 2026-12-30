package dev.vexutility.module;

import dev.vexutility.config.ModConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.EntityHitResult;

/** Runs only in an integrated singleplayer world and uses vanilla's local attack routine. */
public final class AutoSwingModule {
    private static final double MAX_RANGE = 3.0D;
    private static final float REQUIRED_CHARGE = 0.90F;
    private AutoSwingModule() {}

    public static void toggle() {
        ModConfig.autoSwingEnabled = !ModConfig.autoSwingEnabled;
        ModConfig.save();
    }

    public static void tick(Minecraft client) {
        if (!ModConfig.autoSwingEnabled || client.player == null || client.level == null
                || client.screen != null || !client.hasSingleplayerServer()) return;
        if (!(client.hitResult instanceof EntityHitResult entityHit)) return;
        if (!(entityHit.getEntity() instanceof LivingEntity target)
                || (!(target instanceof Player) && !(target instanceof Villager))
                || target == client.player || !target.isAlive()
                || client.player.distanceToSqr(target) > MAX_RANGE * MAX_RANGE) return;
        if (client.player.getAttackStrengthScale(0.0F) >= REQUIRED_CHARGE) {
            client.startAttack();
        }
    }
}
