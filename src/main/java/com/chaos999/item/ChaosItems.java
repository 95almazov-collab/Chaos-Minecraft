package com.chaos999.item;

import com.chaos999.Chaos999;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ChaosItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, Chaos999.MOD_ID);
    public static final RegistryObject<Item> RAINBOW_TORNADO_STAFF = ITEMS.register("rainbow_tornado_staff",
            () -> new RainbowTornadoStaff(new Item.Properties().stacksTo(1).durability(256)));
}
