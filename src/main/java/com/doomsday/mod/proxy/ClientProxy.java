package com.doomsday.mod.proxy;

import com.doomsday.mod.DoomsdayMod;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

public class ClientProxy extends CommonProxy {
    @Override
    public void init(IEventBus modBus) {
        super.init(modBus);
        modBus.addListener(this::clientSetup);
    }

    private void clientSetup(FMLClientSetupEvent event) {
        LOGGER.info("{}: setup do cliente", DoomsdayMod.MODID);
    }
}
