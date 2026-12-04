package com.mussy.dreamstalker;

import com.mojang.serialization.Codec;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig.Type;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(HorrorMod.MODID)
public class HorrorMod {
    public static final String MODID = "dreamstalker";

    public static final DeferredRegister<MobEffect> MOB_EFFECTS =
            DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, MODID);

    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MODID);

    public static final DeferredRegister<Codec<? extends ChunkGenerator>> CHUNK_GENERATORS =
            DeferredRegister.create(Registries.CHUNK_GENERATOR, MODID);

    public static final RegistryObject<MobEffect> BLEEDING =
            MOB_EFFECTS.register("bleeding", BleedingEffect::new);

    public static final RegistryObject<EntityType<StalkerEntity>> STALKER =
            ENTITIES.register("stalker", () -> EntityType.Builder.of(StalkerEntity::new, MobCategory.MONSTER)
                    .sized(1.1F, 2.3F)
                    .clientTrackingRange(64)
                    .build("stalker"));

    public static final RegistryObject<Codec<NightmareChunkGenerator>> NIGHTMARE_GENERATOR =
            CHUNK_GENERATORS.register("nightmare_generator", () -> NightmareChunkGenerator.CODEC);

    public HorrorMod() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        ModItems.ITEMS.register(modEventBus);
        ModSounds.SOUND_EVENTS.register(modEventBus);
        MOB_EFFECTS.register(modEventBus);
        ENTITIES.register(modEventBus);
        CHUNK_GENERATORS.register(modEventBus);

        ModLoadingContext.get().registerConfig(Type.COMMON, ModConfig.SPEC);

        modEventBus.addListener(this::registerAttributes);
        modEventBus.addListener(this::addCreative);

        MinecraftForge.EVENT_BUS.register(new AntiCheatHandler());
        MinecraftForge.EVENT_BUS.register(new BandageAndBleedingHandler());
        MinecraftForge.EVENT_BUS.register(new NoNaturalRegenHandler());
        MinecraftForge.EVENT_BUS.register(new HideUnderBedHandler());
        MinecraftForge.EVENT_BUS.register(new DimensionHandler());
        MinecraftForge.EVENT_BUS.register(new DreamStageHandler());
        MinecraftForge.EVENT_BUS.register(new StalkingAndLearningHandler());
        MinecraftForge.EVENT_BUS.register(new AggressionAttackHandler());
        MinecraftForge.EVENT_BUS.register(new MedicInteractionHandler());
    }

    private void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(STALKER.get(), StalkerEntity.createAttributes().build());
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES || event.getTabKey() == CreativeModeTabs.COMBAT) {
            event.accept(ModItems.BANDAGE);
        }
    }

    @Mod.EventBusSubscriber(modid = MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientModEvents {
        @SubscribeEvent
        public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerEntityRenderer(STALKER.get(), StalkerRenderer::new);
        }

        @SubscribeEvent
        public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
            event.registerLayerDefinition(StalkerModel.LAYER_LOCATION, StalkerModel::createBodyLayer);
        }
    }
}
