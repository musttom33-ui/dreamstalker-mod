package com.mussy.dreamstalker;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class StalkerEntity extends Monster {
    private static final EntityDataAccessor<Boolean> STALKING_ONLY =
            SynchedEntityData.defineId(StalkerEntity.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Float> NECK_EXTENSION =
            SynchedEntityData.defineId(StalkerEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<String> DISGUISE_ID =
            SynchedEntityData.defineId(StalkerEntity.class, EntityDataSerializers.STRING);

    private static final String[] DISGUISES = {
            "minecraft:cow",
            "minecraft:sheep",
            "minecraft:pig",
            "minecraft:chicken",
            "minecraft:fox",
            "minecraft:cat"
    };

    public StalkerEntity(EntityType<? extends Monster> entityType, Level level) {
        super(entityType, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 80.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.32D)
                .add(Attributes.ATTACK_DAMAGE, 8.0D)
                .add(Attributes.FOLLOW_RANGE, 64.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.6D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(STALKING_ONLY, false);
        this.entityData.define(NECK_EXTENSION, 0.0F);
        this.entityData.define(DISGUISE_ID, "");
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.15D, false));
        this.goalSelector.addGoal(2, new StalkerAIGoals.CoverNeckPeekGoal(this));
        this.goalSelector.addGoal(3, new StalkerAIGoals.SoundBaitGoal(this));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 16.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new PredatorHuntingGoal(this));
    }

    @Override
    public MobType getMobType() {
        return MobType.UNDEAD;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("StalkingOnly", this.isStalkingOnly());
        tag.putFloat("NeckExtension", this.getNeckExtension());
        tag.putString("DisguiseId", this.getDisguiseId());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.setStalkingOnly(tag.getBoolean("StalkingOnly"));
        this.setNeckExtension(tag.getFloat("NeckExtension"));
        this.setDisguiseId(tag.getString("DisguiseId"));
    }

    public boolean isStalkingOnly() {
        return this.entityData.get(STALKING_ONLY);
    }

    public void setStalkingOnly(boolean stalkingOnly) {
        this.entityData.set(STALKING_ONLY, stalkingOnly);
    }

    public float getNeckExtension() {
        return this.entityData.get(NECK_EXTENSION);
    }

    public void setNeckExtension(float neckExtension) {
        this.entityData.set(NECK_EXTENSION, Math.max(0.0F, Math.min(1.0F, neckExtension)));
    }

    public String getDisguiseId() {
        return this.entityData.get(DISGUISE_ID);
    }

    public void setDisguiseId(String disguiseId) {
        this.entityData.set(DISGUISE_ID, disguiseId == null ? "" : disguiseId);
    }

    public boolean isDisguised() {
        return !this.getDisguiseId().isEmpty();
    }

    public void pickRandomDisguise() {
        this.setDisguiseId(DISGUISES[this.random.nextInt(DISGUISES.length)]);
    }
}
