package com.chaos999.item;

import com.chaos999.Chaos999;
import com.chaos999.block.ChaosBlocks;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ChaosBlockItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, Chaos999.MOD_ID);
    public static final RegistryObject<Item> CHAOS_BLOCK = ITEMS.register("chaos_block",
            () -> new BlockItem(ChaosBlocks.CHAOS_BLOCK.get(), new Item.Properties()));
    public static final RegistryObject<Item> CHAOS_GATE = ITEMS.register("chaos_gate",
            () -> new BlockItem(ChaosBlocks.CHAOS_GATE.get(), new Item.Properties()));
}