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
            if (target instanceof StalkerEntity) return false;

            if (target instanceof Player) {
                return !stalker.isDisguisedAsPlayer();
            }

            return target instanceof Animal || target instanceof Villager || target instanceof IronGolem;
        });
        this.stalker = stalker;
    }

    @Override
    public boolean canUse() {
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
            serverLevel.sendParticles(BandageAndBleedingHandler.BLOOD_PARTICLE,
                    this.target.getX(), this.target.getY() + 0.15, this.target.getZ(),
                    30, 0.55, 0.1, 0.55, 0.01);
        }
    }
}
