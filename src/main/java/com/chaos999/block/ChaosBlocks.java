package com.chaos999.block;

import com.chaos999.Chaos999;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ChaosBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, Chaos999.MOD_ID);
    public static final RegistryObject<Block> CHAOS_BLOCK = BLOCKS.register("chaos_block",
            () -> new Block(Block.Properties.of().mapColor(MapColor.COLOR_PURPLE).strength(4.0F, 12.0F)
                    .sound(SoundType.AMETHYST).lightLevel(state -> 10)));
    public static final RegistryObject<Block> CHAOS_GATE = BLOCKS.register("chaos_gate",
            () -> new ChaosGateBlock(Block.Properties.of().mapColor(MapColor.COLOR_CYAN).strength(3.0F, 8.0F)
                    .sound(SoundType.GLASS).lightLevel(state -> 12).noOcclusion()));
}