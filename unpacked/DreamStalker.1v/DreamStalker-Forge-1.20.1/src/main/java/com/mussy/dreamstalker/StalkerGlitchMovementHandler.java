package com.mussy.dreamstalker;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class StalkerGlitchMovementHandler {

    @SubscribeEvent
    public void onLivingTick(LivingEvent.LivingTickEvent event) {
        if (!(event.getEntity() instanceof StalkerEntity stalker)) return;
        if (stalker.level().isClientSide) return;

        // Only emit glitch particles when in true 3D form (not disguised as a farm animal)
        if (stalker.isDisguised()) return;

        // Check horizontal movement speed (or wall climbing)
        Vec3 delta = stalker.getDeltaMovement();
        double horizontalSpeedSq = delta.x * delta.x + delta.z * delta.z;
        boolean isMoving = horizontalSpeedSq > 0.0025D || stalker.onClimbable() || stalker.walkAnimation.speed() > 0.1F;

        if (isMoving && stalker.level() instanceof ServerLevel serverLevel) {
            // Spawn glitchy portal & dark static particles around the 3D mesh every 2 ticks
            if (stalker.tickCount % 2 == 0) {
                serverLevel.sendParticles(
                        ParticleTypes.REVERSE_PORTAL,
                        stalker.getX(),
                        stalker.getY() + 1.2D,
                        stalker.getZ(),
                        4,
                        0.55D, 0.95D, 0.55D,
                        0.08D
                );

                serverLevel.sendParticles(
                        ParticleTypes.PORTAL,
                        stalker.getX(),
                        stalker.getY() + 1.4D,
                        stalker.getZ(),
                        3,
                        0.65D, 1.0D, 0.65D,
                        0.12D
                );
            }

            // Extra heavy glitch burst when sprinting/chasing fast
            if (horizontalSpeedSq > 0.03D && stalker.tickCount % 3 == 0) {
                serverLevel.sendParticles(
                        ParticleTypes.SQUID_INK,
                        stalker.getX(),
                        stalker.getY() + 1.0D,
                        stalker.getZ(),
                        3,
                        0.45D, 0.8D, 0.45D,
                        0.02D
                );
            }
        }
    }
}
