package com.mussy.dreamstalker;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.util.Mth;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

public class NightmareChunkGenerator extends ChunkGenerator {
    public static final Codec<NightmareChunkGenerator> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    BiomeSource.CODEC.fieldOf("biome_source").forGetter(gen -> gen.biomeSource)
            ).apply(instance, NightmareChunkGenerator::new)
    );

    public NightmareChunkGenerator(BiomeSource biomeSource) {
        super(biomeSource);
    }

    @Override
    protected Codec<? extends ChunkGenerator> codec() {
        return CODEC;
    }

    @Override
    public void applyCarvers(WorldGenRegion level, long seed, RandomState random, BiomeManager biomeManager,
                             StructureManager structureManager, ChunkAccess chunk, GenerationStep.Carving step) {
    }

    @Override
    public void buildSurface(WorldGenRegion level, StructureManager structureManager, RandomState random, ChunkAccess chunk) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int chunkX = chunk.getPos().getMinBlockX();
        int chunkZ = chunk.getPos().getMinBlockZ();

        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                int worldX = chunkX + x;
                int worldZ = chunkZ + z;
                int surfaceY = getSurfaceHeight(worldX, worldZ);

                for (int y = chunk.getMinBuildHeight(); y <= surfaceY; y++) {
                    pos.set(x, y, z);
                    if (y == chunk.getMinBuildHeight()) {
                        chunk.setBlockState(pos, Blocks.BEDROCK.defaultBlockState(), false);
                    } else if (y == surfaceY) {
                        // Cursed gray grass/mycelium and bone ridges
                        if ((Math.abs(worldX * 31 + worldZ * 17) % 19) == 0) {
                            chunk.setBlockState(pos, Blocks.BONE_BLOCK.defaultBlockState(), false);
                        } else {
                            chunk.setBlockState(pos, Blocks.MYCELIUM.defaultBlockState(), false);
                        }
                    } else if (y > surfaceY - 4) {
                        chunk.setBlockState(pos, Blocks.SOUL_SOIL.defaultBlockState(), false);
                    } else {
                        chunk.setBlockState(pos, Blocks.DEEPSLATE.defaultBlockState(), false);
                    }
                }

                // Eerie dead obsidian pillars scattered across the cursed Overworld
                if (Math.floorMod(worldX, 24) == 0 && Math.floorMod(worldZ, 24) == 0) {
                    int pillarHeight = 4 + Math.abs((worldX + worldZ) % 5);
                    for (int h = 1; h <= pillarHeight; h++) {
                        pos.set(x, surfaceY + h, z);
                        chunk.setBlockState(pos, Blocks.OBSIDIAN.defaultBlockState(), false);
                    }
                }
            }
        }
    }

    private int getSurfaceHeight(int worldX, int worldZ) {
        double wave = Mth.sin(worldX * 0.06F) * 2.5D + Mth.cos(worldZ * 0.06F) * 2.5D;
        return 64 + (int) wave;
    }

    @Override
    public void spawnOriginalMobs(WorldGenRegion level) {
    }

    @Override
    public int getGenDepth() {
        return 320;
    }

    @Override
    public CompletableFuture<ChunkAccess> fillFromNoise(Executor executor, Blender blender, RandomState random,
                                                      StructureManager structureManager, ChunkAccess chunk) {
        return CompletableFuture.completedFuture(chunk);
    }

    @Override
    public int getSeaLevel() {
        return 63;
    }

    @Override
    public int getMinY() {
        return -64;
    }

    @Override
    public int getBaseHeight(int x, int z, Heightmap.Types type, LevelHeightAccessor level, RandomState random) {
        return getSurfaceHeight(x, z) + 1;
    }

    @Override
    public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor height, RandomState random) {
        int top = getSurfaceHeight(x, z);
        int minY = height.getMinBuildHeight();
        BlockState[] states = new BlockState[height.getHeight()];
        for (int i = 0; i < states.length; i++) {
            int y = minY + i;
            if (y <= top) {
                states[i] = (y == top) ? Blocks.MYCELIUM.defaultBlockState() : Blocks.DEEPSLATE.defaultBlockState();
            } else {
                states[i] = Blocks.AIR.defaultBlockState();
            }
        }
        return new NoiseColumn(minY, states);
    }

    @Override
    public void addDebugScreenInfo(List<String> info, RandomState random, BlockPos pos) {
        info.add("DreamStalker Nightmare Realm");
    }
}
