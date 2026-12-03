package com.mussy.dreamstalker;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import net.minecraftforge.event.CommandEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.Set;

public class AntiCheatHandler {
    private static final Set<String> BLOCKED_COMMANDS = Set.of(
            "gamemode", "give", "tp", "teleport", "time", "kill", "effect",
            "clear", "xp", "experience", "enchant", "summon", "fill", "setblock",
            "difficulty", "gamerule", "weather", "locate", "spreadplayers", "op", "deop"
    );

    private static void sendBlockedMessage(ServerPlayer player) {
        player.sendSystemMessage(Component.literal("cheats does not available").withStyle(ChatFormatting.RED));
    }

    @SubscribeEvent
    public void onCommand(CommandEvent event) {
        if (!ModConfig.ENABLE_ANTI_CHEAT.get()) return;

        String raw = event.getParseResults().getReader().getString().trim();
        if (raw.startsWith("/")) {
            raw = raw.substring(1);
        }
        String rootCmd = raw.split(" ")[0].toLowerCase();
        if (rootCmd.contains(":")) {
            rootCmd = rootCmd.substring(rootCmd.indexOf(':') + 1);
        }

        if (BLOCKED_COMMANDS.contains(rootCmd)) {
            event.setCanceled(true);
            if (event.getParseResults().getContext().getSource().getEntity() instanceof ServerPlayer player) {
                sendBlockedMessage(player);
            }
        }
    }

    @SubscribeEvent
    public void onGameModeChange(PlayerEvent.PlayerChangeGameModeEvent event) {
        if (!ModConfig.ENABLE_ANTI_CHEAT.get()) return;

        GameType target = event.getNewGameMode();
        if (target == GameType.CREATIVE || target == GameType.SPECTATOR) {
            event.setCanceled(true);
            if (event.getEntity() instanceof ServerPlayer player) {
                sendBlockedMessage(player);
            }
        }
    }

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !ModConfig.ENABLE_ANTI_CHEAT.get()) return;

        MinecraftServer server = event.getServer();
        if (server != null && server.isPublished()) {
            // Ensure LAN cannot allow cheats
            server.getPlayerList().setAllowCheatsForAllPlayers(false);
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                if (player.gameMode.getGameModeForPlayer() == GameType.CREATIVE
                        || player.gameMode.getGameModeForPlayer() == GameType.SPECTATOR) {
                    player.setGameMode(GameType.SURVIVAL);
                    sendBlockedMessage(player);
                }
            }
        }
    }
}
