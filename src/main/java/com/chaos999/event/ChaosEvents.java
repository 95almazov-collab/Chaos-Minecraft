package com.chaos999.event;

import com.chaos999.Chaos999;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Vector3f;

import java.nio.charset.StandardCharsets;
import java.util.*;

@Mod.EventBusSubscriber(modid = Chaos999.MOD_ID)
public class ChaosEvents {
    private static final int EVENT_INTERVAL = 30 * 20;
    private static final Map<UUID, Integer> TIMERS = new HashMap<>();
    private static final Map<UUID, net.minecraft.server.level.ServerBossEvent> BARS = new HashMap<>();
    private static final Map<UUID, List<ChaosEffect>> EFFECTS = new HashMap<>();
    private static final Vector3f[] COLORS = {
            new Vector3f(1, .1F, .1F), new Vector3f(1, .5F, .05F),
            new Vector3f(1, 1, .1F), new Vector3f(.1F, 1, .2F),
            new Vector3f(.1F, .5F, 1), new Vector3f(.7F, .1F, 1)
    };

    private static UUID key(ServerLevel level) {
        return UUID.nameUUIDFromBytes(level.dimension().location().toString().getBytes(StandardCharsets.UTF_8));
    }

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        TIMERS.clear(); BARS.clear(); EFFECTS.clear();
        for (ServerLevel level : event.getServer().getAllLevels()) TIMERS.put(key(level), EVENT_INTERVAL);
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        TIMERS.clear(); BARS.clear(); EFFECTS.clear();
    }

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level)) return;
        UUID id = key(level);
        int remaining = TIMERS.getOrDefault(id, EVENT_INTERVAL) - 1;
        if (remaining <= 0) { startRandomEvent(level); remaining = EVENT_INTERVAL; }
        TIMERS.put(id, remaining);

        net.minecraft.server.level.ServerBossEvent bar = BARS.computeIfAbsent(id, k ->
                new net.minecraft.server.level.ServerBossEvent(Component.literal("CHAOS 999"),
                        BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.PROGRESS));
        bar.setName(Component.literal("ХАОС 999 — событие через " + ((remaining + 19) / 20) + " сек."));
        bar.setProgress(Math.max(0F, Math.min(1F, remaining / (float) EVENT_INTERVAL)));
        for (ServerPlayer player : level.players()) if (!bar.getPlayers().contains(player)) bar.addPlayer(player);
        for (ServerPlayer player : new ArrayList<>(bar.getPlayers()))
            if (player.serverLevel() != level) bar.removePlayer(player);

        List<ChaosEffect> effects = EFFECTS.computeIfAbsent(id, k -> new ArrayList<>());
        Iterator<ChaosEffect> it = effects.iterator();
        while (it.hasNext()) if (it.next().tick(level)) it.remove();
    }

    private static void startRandomEvent(ServerLevel level) {
        List<ServerPlayer> players = level.players();
        if (players.isEmpty()) return;
        List<Integer> choices = new ArrayList<>(Arrays.asList(0, 1, 2));
        Collections.shuffle(choices, new Random(level.random.nextLong()));
        int count = 2 + level.random.nextInt(2); // two or three different events every 30 seconds
        level.getServer().getPlayerList().broadcastSystemMessage(
                Component.literal("§c§l⚡ CHAOS 999: ЗАПУСК " + count + " ИВЕНТОВ ОДНОВРЕМЕННО!"), false);
        for (int i = 0; i < count; i++) {
            switch (choices.get(i)) {
                case 0 -> startTornadoes(level, players);
                case 1 -> startMeteors(level, players);
                case 2 -> startShockwaves(level, players);
            }
        }
    }

    private static void startTornadoes(ServerLevel level, List<ServerPlayer> players) {
        level.getServer().getPlayerList().broadcastSystemMessage(
                Component.literal("§d🌪 Радужные торнадо появились!"), false);
        List<ChaosEffect> effects = EFFECTS.computeIfAbsent(key(level), k -> new ArrayList<>());
        for (ServerPlayer player : players) {
            Vec3 p = player.position().add(level.random.nextInt(17) - 8, 0, level.random.nextInt(17) - 8);
            effects.add(new TornadoEffect(p));
        }
    }

    private static void startMeteors(ServerLevel level, List<ServerPlayer> players) {
        level.getServer().getPlayerList().broadcastSystemMessage(
                Component.literal("§e☄ МЕТЕОРИТНЫЙ ДОЖДЬ! ИЩИ УКРЫТИЕ!"), false);
        List<ChaosEffect> effects = EFFECTS.computeIfAbsent(key(level), k -> new ArrayList<>());
        for (ServerPlayer player : players) {
            for (int i = 0; i < 9; i++) {
                Vec3 p = player.position().add(level.random.nextInt(25) - 12, 0, level.random.nextInt(25) - 12);
                effects.add(new MeteorEffect(p.x, p.z, player.getY() + 24 + level.random.nextInt(12), 20 + i * 5));
            }
        }
    }

    private static void startShockwaves(ServerLevel level, List<ServerPlayer> players) {
        level.getServer().getPlayerList().broadcastSystemMessage(
                Component.literal("§b✦ РАДУЖНЫЕ УДАРНЫЕ ВОЛНЫ!"), false);
        for (ServerPlayer player : players) {
            Vec3 p = player.position();
            level.sendParticles(new DustParticleOptions(COLORS[3], 2.5F),
                    p.x, p.y + 1, p.z, 220, 7, 3, 7, .25);
            AABB area = new AABB(p, p).inflate(7, 4, 7);
            for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area, e -> e != player)) {
                entity.hurt(level.damageSources().magic(), 8F);
                Vec3 push = entity.position().subtract(p);
                if (push.lengthSqr() > 0.001) {
                    push = push.normalize().scale(1.5);
                    entity.push(push.x, .9, push.z);
                }
            }
        }
    }

    private abstract static class ChaosEffect {
        int age;
        abstract boolean tick(ServerLevel level);
    }

    private static class TornadoEffect extends ChaosEffect {
        Vec3 center;
        TornadoEffect(Vec3 center) { this.center = center; }

        @Override boolean tick(ServerLevel level) {
            age++;
            center = center.add(Math.sin(age * .035) * .035, 0, Math.cos(age * .035) * .035);
            for (int y = 0; y < 13; y++) for (int side = 0; side < 7; side++) {
                double radius = .8 + y * .17;
                double angle = age * .22 + y * .35 + side * Math.PI * 2 / 7;
                Vector3f color = COLORS[(age / 3 + y + side) % COLORS.length];
                level.sendParticles(new DustParticleOptions(color, 1.5F),
                        center.x + Math.cos(angle) * radius, center.y + y * .34,
                        center.z + Math.sin(angle) * radius, 1, .03, .05, .03, .01);
            }
            AABB area = new AABB(center, center).inflate(3.5, 5, 3.5);
            for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area, e -> !(e instanceof Player))) {
                Vec3 pull = center.subtract(entity.position());
                entity.push(-pull.z * .025, .12, pull.x * .025);
                if (age % 25 == 0) entity.hurt(level.damageSources().magic(), 1F);
            }
            return age >= 160;
        }
    }

    private static class MeteorEffect extends ChaosEffect {
        final double x, z;
        double y;
        final int delay;
        MeteorEffect(double x, double z, double y, int delay) {
            this.x = x; this.z = z; this.y = y; this.delay = delay;
        }

        @Override boolean tick(ServerLevel level) {
            age++;
            if (age < delay) return false;
            y -= .8;
            level.sendParticles(new DustParticleOptions(COLORS[1], 3F), x, y, z, 18, .35, .35, .35, .08);
            level.sendParticles(new DustParticleOptions(COLORS[0], 2F), x, y + .8, z, 8, .2, .2, .2, .04);
            int ground = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, BlockPos.containing(x, y, z)).getY();
            if (y <= ground + .5) {
                level.explode(null, x, y, z, 2F, Level.ExplosionInteraction.NONE);
                return true;
            }
            return false;
        }
    }
}