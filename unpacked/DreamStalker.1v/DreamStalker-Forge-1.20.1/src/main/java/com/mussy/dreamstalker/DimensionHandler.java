package com.mussy.dreamstalker;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.List;

public class DimensionHandler {
    public static final ResourceKey<Level> NIGHTMARE_DIM_KEY =
            ResourceKey.create(Registries.DIMENSION, new ResourceLocation(HorrorMod.MODID, "nightmare_realm"));

    public static void sendToNightmare(ServerPlayer player, int durationTicks) {
        MinecraftServer server = player.getServer();
        if (server == null) return;

        ServerLevel nightmareLevel = server.getLevel(NIGHTMARE_DIM_KEY);
        if (nightmareLevel == null) return;

        PlayerProgressionData data = PlayerProgressionData.load(player);
        if (data.hidingUnderBed) {
            HideUnderBedHandler.exitUnderBed(player, data);
        }

        if (!data.inNightmare) {
            data.returnDimension = player.level().dimension().location().toString();
            data.returnX = player.getX();
            data.returnY = player.getY();
            data.returnZ = player.getZ();
        }

        data.inNightmare = true;
        data.nightmareTicksLeft = durationTicks;
        data.save(player);

        int spawnX = (int) player.getX();
        int spawnZ = (int) player.getZ();
        int topY = nightmareLevel.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, spawnX, spawnZ);
        if (topY < 60) topY = 66;

        // Place a rare Exit Bed structure 45-65 blocks away
        int bedOffsetX = (player.getRandom().nextBoolean() ? 1 : -1) * (45 + player.getRandom().nextInt(20));
        int bedOffsetZ = (player.getRandom().nextBoolean() ? 1 : -1) * (45 + player.getRandom().nextInt(20));
        BlockPos exitBedPos = new BlockPos(spawnX + bedOffsetX,
                nightmareLevel.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, spawnX + bedOffsetX, spawnZ + bedOffsetZ),
                spawnZ + bedOffsetZ);
        nightmareLevel.setBlockAndUpdate(exitBedPos.below(), Blocks.OBSIDIAN.defaultBlockState());
        nightmareLevel.setBlockAndUpdate(exitBedPos, Blocks.RED_BED.defaultBlockState());

        player.teleportTo(nightmareLevel, spawnX + 0.5, topY + 1.0, spawnZ + 0.5, player.getYRot(), player.getXRot());
        player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 100, 0));
        nightmareLevel.playSound(null, player.blockPosition(), SoundEvents.AMBIENT_CAVE.value(), SoundSource.AMBIENT, 1.2F, 0.5F);
        player.displayClientMessage(Component.literal("You cannot wake up... Survive or find the Exit Bed!").withStyle(ChatFormatting.DARK_RED), true);

        // Spawn the Stalker chasing the player inside the Nightmare Dimension
        StalkerEntity stalker = HorrorMod.STALKER.get().create(nightmareLevel);
        if (stalker != null) {
            stalker.moveTo(spawnX + 18.0, topY + 1.0, spawnZ + 18.0, 0, 0);
            stalker.setAggressive(true);
            stalker.setTarget(player);
            nightmareLevel.addFreshEntity(stalker);
        }
    }

    public static void returnFromNightmare(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null) return;

        PlayerProgressionData data = PlayerProgressionData.load(player);
        ResourceKey<Level> targetKey = ResourceKey.create(Registries.DIMENSION, data.getReturnDimensionLocation());
        ServerLevel targetLevel = server.getLevel(targetKey);
        if (targetLevel == null) {
            targetLevel = server.overworld();
        }

        // Despawn nightmare stalkers near the player
        if (player.level() instanceof ServerLevel currentNightmare) {
            List<StalkerEntity> nearby = currentNightmare.getEntitiesOfClass(StalkerEntity.class, new AABB(player.blockPosition()).inflate(96));
            nearby.forEach(StalkerEntity::discard);
        }

        data.inNightmare = false;
        data.nightmareTicksLeft = 0;
        data.save(player);

        player.teleportTo(targetLevel, data.returnX, data.returnY, data.returnZ, player.getYRot(), player.getXRot());
        player.removeEffect(MobEffects.DARKNESS);
        player.removeEffect(MobEffects.BLINDNESS);
        targetLevel.playSound(null, player.blockPosition(), SoundEvents.PLAYER_BREATH, SoundSource.PLAYERS, 1.0F, 0.8F);
        player.displayClientMessage(Component.literal("You woke up in a cold sweat.").withStyle(ChatFormatting.GRAY), true);
    }

    @SubscribeEvent
    public void onNightmareTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide) return;
        if (!(event.player instanceof ServerPlayer player)) return;

        PlayerProgressionData data = PlayerProgressionData.load(player);
        if (!data.inNightmare) return;

        if (player.level().dimension() != NIGHTMARE_DIM_KEY) {
            data.inNightmare = false;
            data.save(player);
            return;
        }

        data.nightmareTicksLeft--;
        if (data.nightmareTicksLeft % 20 == 0) {
            int sec = Math.max(0, data.nightmareTicksLeft / 20);
            player.displayClientMessage(Component.literal("NIGHTMARE: " + sec + "s remaining").withStyle(ChatFormatting.DARK_RED), true);
        }

        if (data.nightmareTicksLeft <= 0) {
            returnFromNightmare(player);
        } else {
            data.save(player);
        }
    }

    @SubscribeEvent
    public void onExitBedClick(PlayerInteractEvent.RightClickBlock event) {
        if (event.getLevel().isClientSide) return;
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        if (player.level().dimension() == NIGHTMARE_DIM_KEY
                && event.getLevel().getBlockState(event.getPos()).getBlock() instanceof BedBlock) {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
            returnFromNightmare(player);
        }
    }
}
