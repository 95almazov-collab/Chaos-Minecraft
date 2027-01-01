package com.chaos999.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class ChaosGateBlock extends Block {
    public ChaosGateBlock(Properties properties) { super(properties); }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            ServerLevel target = null;
            for (int i = 1; i <= 50; i++) {
                ResourceKey<Level> key = ResourceKey.create(Registries.DIMENSION,
                        new ResourceLocation("chaos999", String.format(java.util.Locale.ROOT, "dimension_%02d", i)));
                target = serverPlayer.getServer().getLevel(key);
                if (target != null) break;
            }
            if (target == null) {
                serverPlayer.sendSystemMessage(Component.literal("§cИзмерения CHAOS 999 не загружены. Нужен datapack с dimension-файлами."));
                return InteractionResult.CONSUME;
            }
            BlockPos spawn = target.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, BlockPos.ZERO).above();
            serverPlayer.teleportTo(target, spawn.getX() + 0.5, spawn.getY(), spawn.getZ() + 0.5,
                    serverPlayer.getYRot(), serverPlayer.getXRot());
            serverPlayer.sendSystemMessage(Component.literal("§dДобро пожаловать в измерение CHAOS 999!"));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}