package com.mussy.dreamstalker;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.List;

public class HideUnderBedHandler {

    @SubscribeEvent
    public void onRightClickBed(PlayerInteractEvent.RightClickBlock event) {
        if (event.getLevel().isClientSide) return;
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        BlockPos pos = event.getPos();
        BlockState state = event.getLevel().getBlockState(pos);

        if (state.getBlock() instanceof BedBlock && player.isShiftKeyDown()) {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);

            PlayerProgressionData data = PlayerProgressionData.load(player);
            if (!data.hidingUnderBed) {
                enterUnderBed(player, pos, data);
            } else {
                exitUnderBed(player, data);
            }
        }
    }

    private void enterUnderBed(ServerPlayer player, BlockPos bedPos, PlayerProgressionData data) {
        ServerLevel level = player.serverLevel();

        // Check if any nearby Stalker has direct line-of-sight as the player hides
        boolean spotted = false;
        AABB searchBox = new AABB(bedPos).inflate(32.0);
        List<StalkerEntity> stalkers = level.getEntitiesOfClass(StalkerEntity.class, searchBox);
        for (StalkerEntity stalker : stalkers) {
            if (stalker.hasLineOfSight(player)) {
                spotted = true;
                break;
            }
        }

        data.hidingUnderBed = true;
        data.hiddenBedPos = bedPos;
        data.spottedEnteringBed = spotted;
        data.save(player);

        player.teleportTo(bedPos.getX() + 0.5, bedPos.getY() + 0.05, bedPos.getZ() + 0.5);
        player.setPose(Pose.SWIMMING);
        player.setForcedPose(Pose.SWIMMING);
        player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 60, 0, false, false, false));

        level.playSound(null, bedPos, SoundEvents.WOOL_STEP, SoundSource.PLAYERS, 0.8F, 0.7F);
        player.displayClientMessage(Component.literal("Hiding under bed... Press Shift to crawl out."), true);
    }

    public static void exitUnderBed(ServerPlayer player, PlayerProgressionData data) {
        BlockPos bedPos = data.hiddenBedPos != null ? data.hiddenBedPos : player.blockPosition();
        data.hidingUnderBed = false;
        data.hiddenBedPos = null;
        data.spottedEnteringBed = false;
        data.save(player);

        player.setForcedPose(null);
        player.setPose(Pose.STANDING);
        player.teleportTo(bedPos.getX() + 0.5, bedPos.getY() + 0.6, bedPos.getZ() + 0.5);
        player.removeEffect(MobEffects.DARKNESS);
        player.serverLevel().playSound(null, bedPos, SoundEvents.WOOL_STEP, SoundSource.PLAYERS, 0.8F, 1.0F);
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide) return;
        if (!(event.player instanceof ServerPlayer player)) return;

        PlayerProgressionData data = PlayerProgressionData.load(player);
        if (!data.hidingUnderBed) return;

        // If bed was destroyed, force exit
        if (data.hiddenBedPos == null || !(player.serverLevel().getBlockState(data.hiddenBedPos).getBlock() instanceof BedBlock)) {
            exitUnderBed(player, data);
            return;
        }

        // Pressing Sneak again after entering lets player crawl out
        if (player.isShiftKeyDown() && player.tickCount % 5 == 0 && player.getDeltaMovement().horizontalDistanceSqr() > 0.0001) {
            exitUnderBed(player, data);
            return;
        }

        // Lock player prone under the bed frame with darkened vision
        player.setForcedPose(Pose.SWIMMING);
        player.setPose(Pose.SWIMMING);
        player.setDeltaMovement(0, 0, 0);
        player.teleportTo(data.hiddenBedPos.getX() + 0.5, data.hiddenBedPos.getY() + 0.05, data.hiddenBedPos.getZ() + 0.5);
        player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 40, 0, false, false, false));
    }
}
