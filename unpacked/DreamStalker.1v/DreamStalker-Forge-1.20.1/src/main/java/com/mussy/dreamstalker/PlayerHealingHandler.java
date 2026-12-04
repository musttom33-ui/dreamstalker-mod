package com.mussy.dreamstalker;

import net.minecraftforge.event.entity.living.LivingHealEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/**
 * Makes bandages the only way players can recover health. Vanilla food-based
 * recovery is part of natural regeneration, so Forge does not expose a reliable
 * food-only cause on LivingHealEvent; other player healing is blocked too.
 */
public class PlayerHealingHandler {
    private static final ThreadLocal<Boolean> BANDAGE_HEALING =
            ThreadLocal.withInitial(() -> false);

    @SubscribeEvent
    public void onPlayerHeal(LivingHealEvent event) {
        if (event.getEntity() instanceof Player && !BANDAGE_HEALING.get()) {
            event.setCanceled(true);
        }
    }

    /** Applies bandage healing while allowing the resulting heal event through. */
    public static void healWithBandage(LivingEntity target, float amount) {
        boolean wasBandageHealing = BANDAGE_HEALING.get();
        BANDAGE_HEALING.set(true);
        try {
            target.heal(amount);
        } finally {
            BANDAGE_HEALING.set(wasBandageHealing);
        }
    }
}
