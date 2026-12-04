package com.mussy.dreamstalker;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingHealEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * Disables player healing from natural regeneration and other non-bandage
 * sources. Healing performed by a bandage is explicitly allowed.
 *
 * Forge's LivingHealEvent does not reliably identify food-based healing, so
 * this also blocks other player healing sources (such as healing potions).
 */
public class NoNaturalRegenHandler {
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
