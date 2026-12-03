package com.mussy.dreamstalker;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.joml.Vector3f;

public class BandageAndBleedingHandler {
    public static final DustParticleOptions BLOOD_PARTICLE =
            new DustParticleOptions(new Vector3f(0.75F, 0.02F, 0.02F), 1.35F);

    @SubscribeEvent
    public void onLivingDamage(LivingDamageEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide) return;

        boolean fromStalker = event.getSource().getEntity() instanceof StalkerEntity;
        float damage = event.getAmount();

        if (fromStalker || damage >= ModConfig.HEAVY_DAMAGE_BLEED_THRESHOLD.get()) {
            int duration = fromStalker ? 600 : 360;
            entity.addEffect(new MobEffectInstance(HorrorMod.BLEEDING.get(), duration, 0, false, true, true));

            if (entity.level() instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(BLOOD_PARTICLE,
                        entity.getX(), entity.getY() + entity.getBbHeight() * 0.5, entity.getZ(),
                        18, 0.35, 0.45, 0.35, 0.05);
            }
        }
    }

    @SubscribeEvent
    public void onLivingTick(LivingEvent.LivingTickEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide) return;

        if (entity.hasEffect(HorrorMod.BLEEDING.get())) {
            if (entity.tickCount % 10 == 0 && entity.level() instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(BLOOD_PARTICLE,
                        entity.getX(), entity.getY() + 0.85, entity.getZ(),
                        5, 0.25, 0.3, 0.25, 0.02);
            }
        }
    }

    @SubscribeEvent
    public void onPlayerDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof Player player) || player.level().isClientSide) return;

        // Play mocking death line if player died to anything OTHER than the Stalker
        if (!(event.getSource().getEntity() instanceof StalkerEntity)) {
            player.level().playSound(null, player.blockPosition(),
                    ModSounds.MOCK_DEATH.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
        }
    }
}
