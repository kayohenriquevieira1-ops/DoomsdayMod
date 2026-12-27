package com.doomsday.mod;

import com.doomsday.mod.proxy.ClientProxy;
import com.doomsday.mod.proxy.CommonProxy;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

@Mod(DoomsdayMod.MODID)
public class DoomsdayMod {
    public static final String MODID = "doomsdaymod";

    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    public static final RegistryObject<CreativeModeTab> DOOMSDAY_TAB =
            CREATIVE_TABS.register("doomsday", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup." + MODID))
                    .icon(() -> new ItemStack(Items.NETHER_STAR))
                    // Item provisorio: troque pelos itens do mod
                    .displayItems((parameters, output) -> output.accept(Items.NETHER_STAR))
                    .build());

    public DoomsdayMod(FMLJavaModLoadingContext context) {
        IEventBus modBus = context.getModEventBus();
        CREATIVE_TABS.register(modBus);

        CommonProxy proxy = DistExecutor.unsafeRunForDist(
                () -> ClientProxy::new,
                () -> CommonProxy::new);
        proxy.init(modBus);
    }
}
