package com.doomsday.mod.proxy;

import com.doomsday.mod.DoomsdayMod;
import com.mojang.logging.LogUtils;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import org.slf4j.Logger;

public class CommonProxy {
    protected static final Logger LOGGER = LogUtils.getLogger();

    public void init(IEventBus modBus) {
        modBus.addListener(this::commonSetup);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        LOGGER.info("{}: setup comum", DoomsdayMod.MODID);
    }
}
