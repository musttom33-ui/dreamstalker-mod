package com.mussy.dreamstalker;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.List;

public class PlayerProgressionData {
    private static final String TAG_ROOT = "DreamStalkerData";

    public int currentPhase = 1; // 1 = Dream, 2 = Stalking, 3 = Learning, 4 = First Attack / Full Aggression
    public int phaseStartDay = 0;
    public boolean fullAggression = false;

    // Nightmare Dimension Return Data
    public boolean inNightmare = false;
    public int nightmareTicksLeft = 0;
    public String returnDimension = "minecraft:overworld";
    public double returnX = 0;
    public double returnY = 70;
    public double returnZ = 0;

    // Hide Under Bed State
    public boolean hidingUnderBed = false;
    public BlockPos hiddenBedPos = null;
    public boolean spottedEnteringBed = false;

    // Learned Player Habits (Phase 3)
    public BlockPos savedBedPos = null;
    public List<BlockPos> frequentPositions = new ArrayList<>();

    public static PlayerProgressionData load(ServerPlayer player) {
        PlayerProgressionData data = new PlayerProgressionData();
        CompoundTag persistent = player.getPersistentData();
        if (!persistent.contains(TAG_ROOT)) {
            long worldDay = player.serverLevel().getDayTime() / 24000L;
            data.phaseStartDay = (int) worldDay;
            data.save(player);
            return data;
        }
        CompoundTag tag = persistent.getCompound(TAG_ROOT);
        data.currentPhase = tag.getInt("CurrentPhase");
        if (data.currentPhase < 1) data.currentPhase = 1;
        data.phaseStartDay = tag.getInt("PhaseStartDay");
        data.fullAggression = tag.getBoolean("FullAggression");

        data.inNightmare = tag.getBoolean("InNightmare");
        data.nightmareTicksLeft = tag.getInt("NightmareTicksLeft");
        if (tag.contains("ReturnDimension")) {
            data.returnDimension = tag.getString("ReturnDimension");
        }
        data.returnX = tag.getDouble("ReturnX");
        data.returnY = tag.getDouble("ReturnY");
        data.returnZ = tag.getDouble("ReturnZ");

        data.hidingUnderBed = tag.getBoolean("HidingUnderBed");
        data.spottedEnteringBed = tag.getBoolean("SpottedEnteringBed");
        if (tag.contains("HiddenBedX")) {
            data.hiddenBedPos = new BlockPos(tag.getInt("HiddenBedX"), tag.getInt("HiddenBedY"), tag.getInt("HiddenBedZ"));
        }

        if (tag.contains("SavedBedX")) {
            data.savedBedPos = new BlockPos(tag.getInt("SavedBedX"), tag.getInt("SavedBedY"), tag.getInt("SavedBedZ"));
        }

        ListTag list = tag.getList("FrequentPositions", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag pTag = list.getCompound(i);
            data.frequentPositions.add(new BlockPos(pTag.getInt("X"), pTag.getInt("Y"), pTag.getInt("Z")));
        }
        return data;
    }

    public void save(ServerPlayer player) {
        CompoundTag tag = new CompoundTag();
        tag.putInt("CurrentPhase", currentPhase);
        tag.putInt("PhaseStartDay", phaseStartDay);
        tag.putBoolean("FullAggression", fullAggression);

        tag.putBoolean("InNightmare", inNightmare);
        tag.putInt("NightmareTicksLeft", nightmareTicksLeft);
        tag.putString("ReturnDimension", returnDimension);
        tag.putDouble("ReturnX", returnX);
        tag.putDouble("ReturnY", returnY);
        tag.putDouble("ReturnZ", returnZ);

        tag.putBoolean("HidingUnderBed", hidingUnderBed);
        tag.putBoolean("SpottedEnteringBed", spottedEnteringBed);
        if (hiddenBedPos != null) {
            tag.putInt("HiddenBedX", hiddenBedPos.getX());
            tag.putInt("HiddenBedY", hiddenBedPos.getY());
            tag.putInt("HiddenBedZ", hiddenBedPos.getZ());
        }

        if (savedBedPos != null) {
            tag.putInt("SavedBedX", savedBedPos.getX());
            tag.putInt("SavedBedY", savedBedPos.getY());
            tag.putInt("SavedBedZ", savedBedPos.getZ());
        }

        ListTag list = new ListTag();
        for (BlockPos pos : frequentPositions) {
            CompoundTag pTag = new CompoundTag();
            pTag.putInt("X", pos.getX());
            pTag.putInt("Y", pos.getY());
            pTag.putInt("Z", pos.getZ());
            list.add(pTag);
        }
        tag.put("FrequentPositions", list);

        player.getPersistentData().put(TAG_ROOT, tag);
    }

    public void recordFrequentPosition(BlockPos pos) {
        if (frequentPositions.size() >= 15) {
            frequentPositions.remove(0);
        }
        frequentPositions.add(pos);
    }

    public BlockPos getRandomLearnedLocation(BlockPos fallback) {
        if (savedBedPos != null && Math.random() < 0.4) {
            return savedBedPos;
        }
        if (!frequentPositions.isEmpty()) {
            return frequentPositions.get((int) (Math.random() * frequentPositions.size()));
        }
        return fallback;
    }

    public ResourceLocation getReturnDimensionLocation() {
        return new ResourceLocation(returnDimension);
    }
}
