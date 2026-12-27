package com.doomsday.mod.proxy;

import com.doomsday.mod.DoomsdayMod;
import com.doomsday.mod.event.SetEvents;
import com.doomsday.mod.network.ModNetwork;
import com.mojang.logging.LogUtils;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import org.slf4j.Logger;

public class CommonProxy {
    protected static final Logger LOGGER = LogUtils.getLogger();

    public void init(IEventBus modBus) {
        modBus.addListener(this::commonSetup);
        MinecraftForge.EVENT_BUS.register(new SetEvents());
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(ModNetwork::register);
        LOGGER.info("{}: setup comum", DoomsdayMod.MODID);
    }
}
