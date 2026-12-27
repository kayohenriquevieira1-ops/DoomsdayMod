package com.aegis.chronicles.proxy;

import com.aegis.chronicles.DoomsdayMod;
import com.aegis.chronicles.network.AbilityPacket;
import com.aegis.chronicles.network.ModNetwork;
import com.aegis.chronicles.registry.ModEntities;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

public class ClientProxy extends CommonProxy {
    private static final KeyMapping ABILITY_KEY = new KeyMapping("key.aegischronicles.ability",
            InputConstants.Type.KEYSYM, InputConstants.KEY_R, "key.categories.aegischronicles");

    @Override
    public void init(IEventBus modBus) {
        super.init(modBus);
        modBus.addListener(this::clientSetup);
        modBus.addListener(this::registerKeys);
        modBus.addListener(this::registerRenderers);
        MinecraftForge.EVENT_BUS.addListener(this::onClientTick);
    }

    private void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(ABILITY_KEY);
    }

    private void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.THROWN_SHIELD.get(), ThrownItemRenderer::new);
        event.registerEntityRenderer(ModEntities.THROWN_STORMBREAKER.get(), ThrownItemRenderer::new);
    }

    private void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        while (ABILITY_KEY.consumeClick()) {
            if (Minecraft.getInstance().player != null) {
                ModNetwork.CHANNEL.sendToServer(new AbilityPacket());
            }
        }
    }

    private void clientSetup(FMLClientSetupEvent event) {
        LOGGER.info("{}: setup do cliente", DoomsdayMod.MODID);
    }
}
