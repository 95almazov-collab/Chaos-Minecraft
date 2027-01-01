package com.chaos999;

import com.chaos999.block.ChaosBlocks;
import com.chaos999.event.ChaosEvents;
import com.chaos999.item.ChaosBlockItems;
import com.chaos999.item.ChaosItems;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(Chaos999.MOD_ID)
public class Chaos999 {
    public static final String MOD_ID = "chaos999";

    public Chaos999() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ChaosBlocks.BLOCKS.register(modBus);
        ChaosItems.ITEMS.register(modBus);
        ChaosBlockItems.ITEMS.register(modBus);
        MinecraftForge.EVENT_BUS.register(new ChaosEvents());
    }
}