package com.aegis.chronicles;

import com.aegis.chronicles.proxy.ClientProxy;
import com.aegis.chronicles.proxy.CommonProxy;
import com.aegis.chronicles.registry.ModEntities;
import com.aegis.chronicles.registry.ModItems;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

@Mod(DoomsdayMod.MODID)
public class DoomsdayMod {
    public static final String MODID = "aegischronicles";

    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    public static final RegistryObject<CreativeModeTab> DOOMSDAY_TAB =
            CREATIVE_TABS.register("doomsday", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup." + MODID))
                    .icon(() -> new ItemStack(ModItems.VIBRANIUM_SHIELD.get()))
                    .displayItems((parameters, output) ->
                            ModItems.ITEMS.getEntries().forEach(item -> output.accept(item.get())))
                    .build());

    public DoomsdayMod(FMLJavaModLoadingContext context) {
        IEventBus modBus = context.getModEventBus();
        CREATIVE_TABS.register(modBus);
        ModItems.ITEMS.register(modBus);
        ModEntities.ENTITIES.register(modBus);

        CommonProxy proxy = DistExecutor.unsafeRunForDist(
                () -> ClientProxy::new,
                () -> CommonProxy::new);
        proxy.init(modBus);
    }
}
