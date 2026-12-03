package com.mussy.dreamstalker;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerSleepInBedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class DreamStageHandler {

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide) return;
        if (!(event.player instanceof ServerPlayer player)) return;

        if (player.tickCount % 40 != 0) return;

        PlayerProgressionData data = PlayerProgressionData.load(player);
        long currentDay = player.serverLevel().getDayTime() / 24000L;
        long elapsedDays = Math.max(0, currentDay - data.phaseStartDay);

        int dreamDays = ModConfig.PHASE1_DREAM_DAYS.get();
        int stalkDays = ModConfig.PHASE2_STALKING_DAYS.get();
        int learnDays = ModConfig.PHASE3_LEARNING_DAYS.get();

        if (data.currentPhase == 1 && elapsedDays >= dreamDays) {
            data.currentPhase = 2;
            data.save(player);
        } else if (data.currentPhase == 2 && elapsedDays >= dreamDays + stalkDays) {
            data.currentPhase = 3;
            data.save(player);
        } else if (data.currentPhase == 3 && elapsedDays >= dreamDays + stalkDays + learnDays) {
            data.currentPhase = 4;
            data.save(player);
        }
    }

    @SubscribeEvent
    public void onPlayerSleep(PlayerSleepInBedEvent event) {
        if (event.getEntity().level().isClientSide) return;
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        PlayerProgressionData data = PlayerProgressionData.load(player);
        data.savedBedPos = event.getPos();
        data.save(player);

        // During Full Aggression Mode (Phase 4), sleeping is immediately interrupted by the Stalker
        if (data.currentPhase == 4 && data.fullAggression) {
            event.setResult(net.minecraft.world.entity.player.Player.BedSleepingProblem.NOT_SAFE);
            player.displayClientMessage(Component.literal("Something is already inside the room with you.").withStyle(ChatFormatting.DARK_RED), true);
            AggressionAttackHandler.triggerManifestation(player);
            return;
        }

        // Phase 1: Dream & Nightmare Stage (Days 1-4)
        if (data.currentPhase == 1) {
            long currentDay = player.serverLevel().getDayTime() / 24000L;
            long dayInStage = Math.max(1, (currentDay - data.phaseStartDay) + 1);

            player.serverLevel().playSound(null, player.blockPosition(),
                    SoundEvents.AMBIENT_CAVE.value(), SoundSource.AMBIENT, 1.0F, 0.55F);

            if (dayInStage == 1) {
                player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 100, 0));
                player.sendSystemMessage(Component.literal("You feel long, crooked eyes watching from the edge of your sleep...").withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
            } else if (dayInStage == 2) {
                player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 80, 0));
                player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 140, 0));
                player.sendSystemMessage(Component.literal("Six legs scratch against the floorboards beneath your bed.").withStyle(ChatFormatting.RED, ChatFormatting.ITALIC));
            } else {
                // Escalating Nightmare event teleports player briefly into the Nightmare Dimension
                player.sendSystemMessage(Component.literal("Your dream twists into blood and ash!").withStyle(ChatFormatting.DARK_RED));
                DimensionHandler.sendToNightmare(player, ModConfig.NIGHTMARE_SURVIVE_SECONDS.get() * 20);
            }
        }
    }
}
