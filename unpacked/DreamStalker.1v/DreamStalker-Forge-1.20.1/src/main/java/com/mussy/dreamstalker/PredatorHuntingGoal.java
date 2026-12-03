package com.mussy.dreamstalker;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;

public class PredatorHuntingGoal extends NearestAttackableTargetGoal<LivingEntity> {
    private final StalkerEntity stalker;

    public PredatorHuntingGoal(StalkerEntity stalker) {
        super(stalker, LivingEntity.class, 10, true, false, target -> {
            if (target instanceof Player || target instanceof StalkerEntity) return false;
            return target instanceof Animal || target instanceof Villager || target instanceof IronGolem;
        });
        this.stalker = stalker;
    }

    @Override
    public boolean canUse() {
        // Out-of-sight hunting during Phases 2 & 3, or active predation in Phase 4
        if (stalker.isStalkingOnly()) {
            Player nearest = stalker.level().getNearestPlayer(stalker, 36.0D);
            if (nearest != null && nearest.hasLineOfSight(stalker)) {
                return false;
            }
        }
        return super.canUse();
    }

    @Override
    public void tick() {
        super.tick();
        if (this.target != null && !this.target.isAlive() && stalker.level() instanceof ServerLevel serverLevel) {
            // Spawn persistent blood pool particles where the animal/villager was killed
            serverLevel.sendParticles(BandageAndBleedingHandler.BLOOD_PARTICLE,
                    this.target.getX(), this.target.getY() + 0.15, this.target.getZ(),
                    30, 0.55, 0.1, 0.55, 0.01);
        }
    }
}
