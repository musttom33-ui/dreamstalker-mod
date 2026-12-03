package com.mussy.dreamstalker;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

public class StalkerAIGoals {

    /**
     * Seeks cover behind walls/trees and stretches the multi-segmented neck around corners to watch the player.
     */
    public static class CoverNeckPeekGoal extends Goal {
        private final StalkerEntity stalker;
        private Player targetPlayer;

        public CoverNeckPeekGoal(StalkerEntity stalker) {
            this.stalker = stalker;
            this.setFlags(EnumSet.of(Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            this.targetPlayer = stalker.level().getNearestPlayer(stalker, 52.0D);
            return this.targetPlayer != null && stalker.isStalkingOnly();
        }

        @Override
        public void tick() {
            if (targetPlayer == null) return;
            stalker.getLookControl().setLookAt(targetPlayer, 30.0F, 30.0F);

            // Raycast from torso to player; if body is behind cover, stretch neck out to peek
            Vec3 torsoPos = stalker.position().add(0, 1.2, 0);
            Vec3 playerEye = targetPlayer.getEyePosition();
            BlockHitResult hit = stalker.level().clip(new ClipContext(
                    torsoPos, playerEye, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, stalker));

            if (hit.getType() == HitResult.Type.BLOCK) {
                stalker.setNeckExtension(Math.min(1.0F, stalker.getNeckExtension() + 0.08F));
            } else {
                stalker.setNeckExtension(Math.max(0.25F, stalker.getNeckExtension() - 0.05F));
            }
        }
    }

    /**
     * Plays decoy footsteps or block break sounds near dark rooms/corners to bait players into ambushes.
     */
    public static class SoundBaitGoal extends Goal {
        private final StalkerEntity stalker;
        private int cooldown = 120;

        public SoundBaitGoal(StalkerEntity stalker) {
            this.stalker = stalker;
        }

        @Override
        public boolean canUse() {
            Player nearest = stalker.level().getNearestPlayer(stalker, 36.0D);
            if (nearest == null) return false;
            if (cooldown > 0) {
                cooldown--;
                return false;
            }
            return true;
        }

        @Override
        public void start() {
            cooldown = 160 + stalker.getRandom().nextInt(140);
            BlockPos lurePos = stalker.blockPosition().offset(
                    stalker.getRandom().nextInt(10) - 5,
                    0,
                    stalker.getRandom().nextInt(10) - 5
            );
            if (stalker.getRandom().nextBoolean()) {
                stalker.level().playSound(null, lurePos, SoundEvents.WOODEN_DOOR_OPEN, SoundSource.BLOCKS, 0.85F, 0.65F);
            } else {
                stalker.level().playSound(null, lurePos, SoundEvents.STONE_STEP, SoundSource.PLAYERS, 0.9F, 0.75F);
            }
        }
    }
}
