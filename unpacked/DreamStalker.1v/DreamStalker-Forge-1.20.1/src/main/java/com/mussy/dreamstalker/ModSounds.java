package com.mussy.dreamstalker;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, HorrorMod.MODID);

    public static final RegistryObject<SoundEvent> MOCK_DEATH = registerSound("mock_death");
    public static final RegistryObject<SoundEvent> GLITCH_KILL = registerSound("glitch_kill");
    public static final RegistryObject<SoundEvent> STALKER_WHISPER = registerSound("stalker_whisper");

    private static RegistryObject<SoundEvent> registerSound(String name) {
        return SOUND_EVENTS.register(name,
                () -> SoundEvent.createVariableRangeEvent(new ResourceLocation(HorrorMod.MODID, name)));
    }
}

