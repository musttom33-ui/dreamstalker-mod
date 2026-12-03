package com.mussy.dreamstalker;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class MedicInteractionHandler {

    @SubscribeEvent
    public void onInteractEntity(PlayerInteractEvent.EntityInteract event) {
        if (event.getLevel().isClientSide) return;

        Player medic = event.getEntity();
        ItemStack held = medic.getItemInHand(event.getHand());
        if (!(held.getItem() instanceof BandageItem)) return;

        if (event.getTarget() instanceof LivingEntity patient) {
            boolean needsCare = patient.getHealth() < patient.getMaxHealth()
                    || patient.hasEffect(HorrorMod.BLEEDING.get());

            if (!needsCare) {
                medic.displayClientMessage(
                        Component.literal("They are not injured or bleeding.").withStyle(ChatFormatting.GRAY),
                        true
                );
                event.setCanceled(true);
                event.setCancellationResult(InteractionResult.FAIL);
                return;
            }

            patient.removeEffect(HorrorMod.BLEEDING.get());
            patient.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 180, 0));

            event.getLevel().playSound(null, patient.blockPosition(),
                    SoundEvents.WOOL_PLACE, SoundSource.PLAYERS, 0.9F, 1.1F);

            if (!medic.getAbilities().instabuild) {
                held.shrink(1);
            }

            medic.displayClientMessage(
                    Component.literal("You bandaged " + patient.getName().getString() + "!").withStyle(ChatFormatting.GREEN),
                    true
            );
            if (patient instanceof Player targetPlayer) {
                targetPlayer.displayClientMessage(
                        Component.literal(medic.getName().getString() + " bandaged your wounds!").withStyle(ChatFormatting.GREEN),
                        true
                );
            }

            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
        }
    }
}
