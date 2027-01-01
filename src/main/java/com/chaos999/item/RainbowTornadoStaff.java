package com.chaos999.item;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public class RainbowTornadoStaff extends Item {
    private static final Vector3f[] COLORS = {
            new Vector3f(1.0F, 0.1F, 0.1F), new Vector3f(1.0F, 0.55F, 0.05F),
            new Vector3f(1.0F, 0.95F, 0.1F), new Vector3f(0.1F, 1.0F, 0.25F),
            new Vector3f(0.1F, 0.55F, 1.0F), new Vector3f(0.65F, 0.15F, 1.0F),
            new Vector3f(1.0F, 0.2F, 0.7F)
    };

    public RainbowTornadoStaff(Properties properties) { super(properties); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide && level instanceof ServerLevel server) {
            Vec3 center = player.position().add(player.getLookAngle().scale(3.0));
            for (int tick = 0; tick < 100; tick++) {
                double y = tick * 0.055;
                double angle = tick * 0.42;
                double radius = 0.55 + tick * 0.009;
                double x = center.x + Math.cos(angle) * radius;
                double z = center.z + Math.sin(angle) * radius;
                Vector3f color = COLORS[tick % COLORS.length];
                server.sendParticles(new DustParticleOptions(color, 1.8F), x, center.y + y, z, 5, 0.12, 0.10, 0.12, 0.01);
            }
            AABB area = new AABB(center, center).inflate(4.5, 3.0, 4.5);
            for (LivingEntity entity : server.getEntitiesOfClass(LivingEntity.class, area, e -> e != player)) {
                Vec3 pull = center.subtract(entity.position()).normalize().scale(0.65);
                entity.push(pull.x, 0.35, pull.z);
                entity.hurt(server.damageSources().magic(), 4.0F);
            }
            stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }
}
