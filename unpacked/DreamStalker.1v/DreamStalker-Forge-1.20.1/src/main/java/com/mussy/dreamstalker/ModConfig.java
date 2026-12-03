package com.mussy.dreamstalker;

import net.minecraftforge.common.ForgeConfigSpec;

public class ModConfig {
    public static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();
    public static final ForgeConfigSpec SPEC;

    public static final ForgeConfigSpec.BooleanValue ENABLE_ANTI_CHEAT;
    public static final ForgeConfigSpec.IntValue PHASE1_DREAM_DAYS;
    public static final ForgeConfigSpec.IntValue PHASE2_STALKING_DAYS;
    public static final ForgeConfigSpec.IntValue PHASE3_LEARNING_DAYS;
    public static final ForgeConfigSpec.DoubleValue HEAVY_DAMAGE_BLEED_THRESHOLD;
    public static final ForgeConfigSpec.IntValue NIGHTMARE_SURVIVE_SECONDS;

    static {
        BUILDER.push("DreamStalker General Settings");

        ENABLE_ANTI_CHEAT = BUILDER
                .comment("Block cheat commands and Creative/Spectator mode switching")
                .define("enableAntiCheat", true);

        PHASE1_DREAM_DAYS = BUILDER
                .comment("Number of in-game days for Phase 1 (Dream & Nightmare Stage)")
                .defineInRange("phase1DreamDays", 4, 1, 30);

        PHASE2_STALKING_DAYS = BUILDER
                .comment("Number of in-game days for Phase 2 (Stalking Stage)")
                .defineInRange("phase2StalkingDays", 5, 1, 30);

        PHASE3_LEARNING_DAYS = BUILDER
                .comment("Number of in-game days for Phase 3 (Learning Stage)")
                .defineInRange("phase3LearningDays", 8, 1, 30);

        HEAVY_DAMAGE_BLEED_THRESHOLD = BUILDER
                .comment("Minimum damage required from non-Stalker sources to trigger Bleeding")
                .defineInRange("heavyDamageBleedThreshold", 5.0D, 1.0D, 40.0D);

        NIGHTMARE_SURVIVE_SECONDS = BUILDER
                .comment("Seconds a player must survive inside the Nightmare Dimension before waking up")
                .defineInRange("nightmareSurviveSeconds", 60, 10, 300);

        BUILDER.pop();
        SPEC = BUILDER.build();
    }
}
