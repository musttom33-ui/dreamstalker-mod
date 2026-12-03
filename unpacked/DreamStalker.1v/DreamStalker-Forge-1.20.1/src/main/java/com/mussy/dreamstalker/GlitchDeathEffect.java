package com.mussy.dreamstalker;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = HorrorMod.MODID, value = Dist.CLIENT)
public class GlitchDeathEffect {
    private static int glitchTicksRemaining = 0;

    @SubscribeEvent
    public static void onClientPlayerDeath(LivingDeathEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && event.getEntity() == mc.player) {
            if (event.getSource().getEntity() instanceof StalkerEntity) {
                glitchTicksRemaining = 100; // 5 seconds of disturbing visual glitching

                // Cut all normal Minecraft music/ambient audio immediately
                mc.getSoundManager().stop();

                // Layer two pitch-shifted tracks of glitch_kill.ogg for a truly broken, disturbing sound
                mc.getSoundManager().play(new SimpleSoundInstance(
                        ModSounds.GLITCH_KILL.get(), SoundSource.MASTER, 1.5F, 0.85F,
                        RandomSource.create(), mc.player.getX(), mc.player.getY(), mc.player.getZ()));
                mc.getSoundManager().play(new SimpleSoundInstance(
                        ModSounds.GLITCH_KILL.get(), SoundSource.MASTER, 1.2F, 1.15F,
                        RandomSource.create(), mc.player.getX(), mc.player.getY(), mc.player.getZ()));
            } else {
                // Accidental death (fall, lava, suffocation, etc.) -> spoken mocking voice line
                mc.getSoundManager().play(new SimpleSoundInstance(
                        ModSounds.MOCK_DEATH.get(), SoundSource.VOICE, 1.2F, 0.95F,
                        RandomSource.create(), mc.player.getX(), mc.player.getY(), mc.player.getZ()));
            }
        }
    }

    @SubscribeEvent
    public static void onRenderOverlay(RenderGuiOverlayEvent.Post event) {
        if (glitchTicksRemaining <= 0) return;
        glitchTicksRemaining--;

        Minecraft mc = Minecraft.getInstance();
        int width = mc.getWindow().getGuiScaledWidth();
        int height = mc.getWindow().getGuiScaledHeight();
        GuiGraphics gui = event.getGuiGraphics();
        RandomSource random = RandomSource.create();

        RenderSystem.enableBlend();
        // Crimson static flash
        gui.fill(0, 0, width, height, 0x55400000);

        // Distorted glitch scanlines & tearing blocks
        for (int i = 0; i < 28; i++) {
            int x1 = random.nextInt(width);
            int y1 = random.nextInt(height);
            int w = 20 + random.nextInt(width / 2);
            int h = 2 + random.nextInt(14);
            int color = switch (random.nextInt(4)) {
                case 0 -> 0xCCFF0000;
                case 1 -> 0xCC000000;
                case 2 -> 0xAAFFFFFF;
                default -> 0xBB550011;
            };
            gui.fill(x1, y1, Math.min(width, x1 + w), Math.min(height, y1 + h), color);
        }
        RenderSystem.disableBlend();
    }
}

