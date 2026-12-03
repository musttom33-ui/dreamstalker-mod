package com.mussy.dreamstalker;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

public class BandageItem extends Item {
    public BandageItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        boolean isInjured = player.getHealth() < player.getMaxHealth()
                || player.hasEffect(HorrorMod.BLEEDING.get());

        // Refuse to wrap bandage if player is at full health and not bleeding
        if (!isInjured) {
            if (!level.isClientSide) {
                player.displayClientMessage(
                        Component.literal("You are not injured or bleeding.").withStyle(ChatFormatting.GRAY),
                        true
                );
            }
            return InteractionResultHolder.fail(stack);
        }

        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity livingEntity) {
        if (!level.isClientSide) {
            livingEntity.removeEffect(HorrorMod.BLEEDING.get());
            livingEntity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 180, 0));
            level.playSound(null, livingEntity.blockPosition(),
                    SoundEvents.WOOL_PLACE, SoundSource.PLAYERS, 0.9F, 1.1F);
        }

        if (livingEntity instanceof Player player && !player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        return stack;
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 32; // Hold right-click for 1.6 seconds to wrap wound
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BOW;
    }
}
