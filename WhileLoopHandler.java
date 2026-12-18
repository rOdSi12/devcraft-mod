package com.devcraft.mod.event;

import com.devcraft.mod.DevCraftMod;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = DevCraftMod.MODID)
public class WhileLoopHandler {
    private static final int TOTAL_ITERATIONS = 5;
    private static final int INTERVAL_TICKS = 40; // 2 секунды

    private static final Map<UUID, LoopState> ACTIVE_LOOPS = new HashMap<>();
    private static final Map<UUID, Long> COOLDOWNS = new HashMap<>();

    public static void trapPlayer(ServerPlayer player, ServerLevel level, BlockPos pos) {
        UUID uuid = player.getUUID();
        long now = level.getServer().overworld().getGameTime();

        if (ACTIVE_LOOPS.containsKey(uuid)) return;
        Long cooldownEnd = COOLDOWNS.get(uuid);
        if (cooldownEnd != null && now < cooldownEnd) return;

        ACTIVE_LOOPS.put(uuid, new LoopState(
                level.dimension(),
                pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5,
                0,
                now + INTERVAL_TICKS
        ));

        player.displayClientMessage(
                Component.literal("while(true) { // Охота опять забыл написать break; }")
                        .withStyle(ChatFormatting.RED),
                true);
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || ACTIVE_LOOPS.isEmpty()) return;

        MinecraftServer server = event.getServer();
        long now = server.overworld().getGameTime();

        Iterator<Map.Entry<UUID, LoopState>> it = ACTIVE_LOOPS.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, LoopState> entry = it.next();
            UUID uuid = entry.getKey();
            LoopState state = entry.getValue();

            if (now < state.nextTick) continue;

            ServerPlayer player = server.getPlayerList().getPlayer(uuid);
            ServerLevel targetLevel = server.getLevel(state.dimension);

            if (player == null || !player.isAlive() || targetLevel == null
                    || !player.level().dimension().equals(state.dimension)) {
                it.remove();
                continue;
            }

            state.iterations++;
            player.teleportTo(targetLevel, state.x, state.y, state.z, player.getYRot(), player.getXRot());
            targetLevel.playSound(null, state.x, state.y, state.z,
                    SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.9F, 1.3F);

            if (state.iterations >= TOTAL_ITERATIONS) {
                player.displayClientMessage(
                        Component.literal("break; // выход из цикла").withStyle(ChatFormatting.GREEN),
                        true);
                COOLDOWNS.put(uuid, now + 100L);
                it.remove();
            } else {
                player.displayClientMessage(
                        Component.literal("java.lang.StackOverflowError [" + state.iterations + "/" + TOTAL_ITERATIONS + "]")
                                .withStyle(ChatFormatting.DARK_RED),
                        true);
                state.nextTick = now + INTERVAL_TICKS;
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        ACTIVE_LOOPS.remove(event.getEntity().getUUID());
        COOLDOWNS.remove(event.getEntity().getUUID());
    }

    private static class LoopState {
        final ResourceKey<Level> dimension;
        final double x, y, z;
        int iterations;
        long nextTick;

        LoopState(ResourceKey<Level> dimension, double x, double y, double z, int iterations, long nextTick) {
            this.dimension = dimension;
            this.x = x;
            this.y = y;
            this.z = z;
            this.iterations = iterations;
            this.nextTick = nextTick;
        }
    }
}
