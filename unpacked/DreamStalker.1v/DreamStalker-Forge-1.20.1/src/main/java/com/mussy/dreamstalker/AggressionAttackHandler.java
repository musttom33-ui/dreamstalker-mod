package com.mussy.dreamstalker;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.List;

public class AggressionAttackHandler {

    public static void triggerManifestation(ServerPlayer player) {
        spawnAggressiveStalker(player, player.serverLevel());
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide) return;
        if (!(event.player instanceof ServerPlayer player)) return;

        PlayerProgressionData data = PlayerProgressionData.load(player);
        boolean inNightmare = player.level().dimension() == DimensionHandler.NIGHTMARE_DIM_KEY;

        // Only trigger aggressive spawns in Phase 4 or inside the Nightmare Dimension
        if (data.currentPhase < 4 && !inNightmare) return;

        int checkInterval = inNightmare ? 120 : 200;
        if (player.tickCount % checkInterval != 0) return;

        ServerLevel level = player.serverLevel();
        List<StalkerEntity> existing = level.getEntitiesOfClass(
                StalkerEntity.class, new AABB(player.blockPosition()).inflate(64.0D));

        if (existing.isEmpty() && player.getRandom().nextFloat() < (inNightmare ? 0.65F : 0.40F)) {
            spawnAggressiveStalker(player, level);
        }
    }

    private static void spawnAggressiveStalker(ServerPlayer player, ServerLevel level) {
        double angle = player.getRandom().nextDouble() * Math.PI * 2.0D;
        double dist = 16.0D + player.getRandom().nextInt(14);

        int spawnX = (int) (player.getX() + Math.cos(angle) * dist);
        int spawnZ = (int) (player.getZ() + Math.sin(angle) * dist);
        int spawnY = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, spawnX, spawnZ);

        StalkerEntity stalker = HorrorMod.STALKER.get().create(level);
        if (stalker != null) {
            stalker.moveTo(spawnX + 0.5, spawnY, spawnZ + 0.5, 0, 0);
            // Force true aggressive form (no animal disguise, not passive)
            stalker.setDisguiseId("");
            stalker.setStalkingOnly(false);
            stalker.setNeckExtension(0.0F);
            stalker.setTarget(player);

            level.addFreshEntity(stalker);
            level.playSound(null, player.blockPosition(),
                    SoundEvents.AMBIENT_CAVE.value(), SoundSource.HOSTILE, 1.2F, 0.5F);
        }
    }
}

