package com.chaos999.event;

import com.chaos999.Chaos999;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.server.ServerLifecycleHooks;
import org.joml.Vector3f;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = Chaos999.MOD_ID)
public class ChaosEvents {
    private static final int EVENT_INTERVAL = 30 * 20;
    private static final Map<UUID, Integer> TIMERS = new HashMap<>();
    private static final Map<UUID, net.minecraft.server.level.ServerBossEvent> BARS = new HashMap<>();
    private static final Vector3f[] COLORS = {
            new Vector3f(1, 0.1F, 0.1F), new Vector3f(1, 0.5F, 0.05F),
            new Vector3f(1, 1, 0.1F), new Vector3f(0.1F, 1, 0.2F),
            new Vector3f(0.1F, 0.5F, 1), new Vector3f(0.7F, 0.1F, 1)
    };

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        TIMERS.clear(); BARS.clear();
        for (ServerLevel level : event.getServer().getAllLevels()) {
            TIMERS.put(level.dimension().location().toString().hashCode() == 0 ? new UUID(0, 0) : UUID.nameUUIDFromBytes(level.dimension().location().toString().getBytes()), EVENT_INTERVAL);
        }
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) { TIMERS.clear(); BARS.clear(); }

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level)) return;
        UUID key = UUID.nameUUIDFromBytes(level.dimension().location().toString().getBytes());
        int remaining = TIMERS.getOrDefault(key, EVENT_INTERVAL) - 1;
        if (remaining <= 0) {
            startRandomEvent(level);
            remaining = EVENT_INTERVAL;
        }
        TIMERS.put(key, remaining);
        net.minecraft.server.level.ServerBossEvent bar = BARS.computeIfAbsent(key, k -> new net.minecraft.server.level.ServerBossEvent(
                Component.literal("Ивент через 30"), BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.PROGRESS));
        bar.setName(Component.literal("Ивент через " + ((remaining + 19) / 20)));
        bar.setProgress(Math.max(0.0F, Math.min(1.0F, remaining / (float) EVENT_INTERVAL)));
        for (ServerPlayer player : level.players()) if (!bar.getPlayers().contains(player)) bar.addPlayer(player);
        for (ServerPlayer player : bar.getPlayers()) if (player.serverLevel() != level) bar.removePlayer(player);
    }

    private static void startRandomEvent(ServerLevel level) {
        level.getServer().getPlayerList().broadcastSystemMessage(Component.literal("§c§l⚡ ХАОС-ИВЕНТ НАЧАЛСЯ!"), false);
        int event = level.random.nextInt(3);
        if (event == 0) {
            level.getServer().getPlayerList().broadcastSystemMessage(Component.literal("§d🌪 Радужный торнадо появился!"), false);
            for (Player player : level.players()) makeTornado(level, player.position());
        } else if (event == 1) {
            level.getServer().getPlayerList().broadcastSystemMessage(Component.literal("§e☄ Метеоритный дождь!"), false);
            for (Player player : level.players()) {
                Vec3 p = player.position();
                for (int i = 0; i < 35; i++) level.sendParticles(new DustParticleOptions(COLORS[i % COLORS.length], 1.5F), p.x + level.random.nextGaussian() * 5, p.y + 5 + level.random.nextDouble() * 8, p.z + level.random.nextGaussian() * 5, 2, 0.2, 0.2, 0.2, 0.02);
            }
        } else {
            level.getServer().getPlayerList().broadcastSystemMessage(Component.literal("§b✦ Цветной взрыв частиц!"), false);
            for (Player player : level.players()) {
                Vec3 p = player.position();
                for (int i = 0; i < 120; i++) level.sendParticles(new DustParticleOptions(COLORS[i % COLORS.length], 1.6F), p.x, p.y + 1, p.z, 1, 3, 2, 3, 0.12);
            }
        }
    }

    public static void makeTornado(ServerLevel level, Vec3 center) {
        for (int y = 0; y < 28; y++) {
            double radius = 0.6 + y * 0.12;
            for (int side = 0; side < 12; side++) {
                double angle = y * 0.38 + side * Math.PI / 6;
                Vector3f color = COLORS[(y + side) % COLORS.length];
                level.sendParticles(new DustParticleOptions(color, 1.7F), center.x + Math.cos(angle) * radius, center.y + y * 0.22, center.z + Math.sin(angle) * radius, 2, 0.08, 0.12, 0.08, 0.02);
            }
        }
    }
}
