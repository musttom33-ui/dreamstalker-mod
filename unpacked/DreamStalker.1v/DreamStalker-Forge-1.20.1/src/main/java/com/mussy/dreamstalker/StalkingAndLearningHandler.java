package com.mussy.dreamstalker;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.List;

public class StalkingAndLearningHandler {
    private static final String PLAYER_DISGUISE_USERNAME = "musttom";

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide) return;
        if (!(event.player instanceof ServerPlayer player)) return;

        if (player.level().dimension() == DimensionHandler.NIGHTMARE_DIM_KEY) return;

        PlayerProgressionData data = PlayerProgressionData.load(player);

        // Phase 3: Record player habits every 15 seconds
        if (data.currentPhase == 3 && player.tickCount % 300 == 0) {
            data.recordFrequentPosition(player.blockPosition());
            data.save(player);
        }

        // Phases 2 and 3: Spawn stalking entity at a distance behind cover/blind spots
        if ((data.currentPhase == 2 || data.currentPhase == 3) && player.tickCount % 200 == 0) {
            ServerLevel level = player.serverLevel();
            List<StalkerEntity> existing = level.getEntitiesOfClass(StalkerEntity.class, new AABB(player.blockPosition()).inflate(70));
            if (existing.isEmpty() && player.getRandom().nextFloat() < 0.45F) {
                spawnStalkerInBlindSpot(player, level, data.currentPhase == 3);
            }

            // Phase 3 sound mimicry (fake footsteps or block breaks)
            if (data.currentPhase == 3 && player.getRandom().nextFloat() < 0.30F) {
                BlockPos baitPos = player.blockPosition().offset(
                        player.getRandom().nextInt(16) - 8,
                        0,
                        player.getRandom().nextInt(16) - 8
                );
                if (player.getRandom().nextBoolean()) {
                    level.playSound(null, baitPos, SoundEvents.STONE_BREAK, SoundSource.BLOCKS, 0.9F, 0.85F);
                } else {
                    level.playSound(null, baitPos, SoundEvents.GRASS_STEP, SoundSource.PLAYERS, 0.9F, 0.7F);
                }
            }
        }
    }

    private void spawnStalkerInBlindSpot(ServerPlayer player, ServerLevel level, boolean closerLearningRange) {
        int minDist = closerLearningRange ? 18 : 30;
        int maxDist = closerLearningRange ? 32 : 50;

        float yawRad = (float) Math.toRadians(player.getYRot());
        double backX = Math.sin(yawRad);
        double backZ = -Math.cos(yawRad);

        double dist = minDist + player.getRandom().nextInt(maxDist - minDist + 1);
        int spawnX = (int) (player.getX() + backX * dist + (player.getRandom().nextInt(12) - 6));
        int spawnZ = (int) (player.getZ() + backZ * dist + (player.getRandom().nextInt(12) - 6));
        int spawnY = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, spawnX, spawnZ);

        StalkerEntity stalker = HorrorMod.STALKER.get().create(level);
        if (stalker != null) {
            stalker.moveTo(spawnX + 0.5, spawnY, spawnZ + 0.5, 0, 0);
            if (closerLearningRange) {
                // Phase 3's ambush uses musttom's player appearance; approaching reveals the monster.
                stalker.setStalkingOnly(false);
                stalker.setNeckExtension(0.0F);
                stalker.setDisguiseId("");
                stalker.setDisguisedAsPlayer(true);
            } else {
                stalker.setDisguiseId("");
                stalker.setDisguisedAsPlayer(false);
                stalker.setStalkingOnly(true);
                stalker.setNeckExtension(1.0F);
            }
            level.addFreshEntity(stalker);
        }
    }
}
