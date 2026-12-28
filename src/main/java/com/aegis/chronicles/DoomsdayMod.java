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

    public static final RegistryObject<CreativeModeTab> HEROES_TAB =
            CREATIVE_TABS.register("heroes", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup." + MODID + ".heroes"))
                    .icon(() -> new ItemStack(ModItems.SPIDER_MAN_RELIC.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(ModItems.HULK_RELIC.get());
                        output.accept(ModItems.SPIDER_MAN_RELIC.get());
                        output.accept(ModItems.BLACK_PANTHER_RELIC.get());
                        output.accept(ModItems.DOCTOR_STRANGE_RELIC.get());
                        output.accept(ModItems.SCARLET_WITCH_RELIC.get());
                        output.accept(ModItems.WOLVERINE_RELIC.get());
                        output.accept(ModItems.STORM_RELIC.get());
                        output.accept(ModItems.CAPTAIN_MARVEL_RELIC.get());
                        output.accept(ModItems.ANT_MAN_RELIC.get());
                        output.accept(ModItems.DEADPOOL_RELIC.get());
                        output.accept(ModItems.VISION_RELIC.get());
                    }).build());

    public static final RegistryObject<CreativeModeTab> VILLAINS_TAB =
            CREATIVE_TABS.register("villains", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup." + MODID + ".villains"))
                    .icon(() -> new ItemStack(ModItems.THANOS_RELIC.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(ModItems.THANOS_RELIC.get());
                        output.accept(ModItems.LOKI_RELIC.get());
                        output.accept(ModItems.ULTRON_RELIC.get());
                        output.accept(ModItems.VENOM_RELIC.get());
                        output.accept(ModItems.MAGNETO_RELIC.get());
                        output.accept(ModItems.GREEN_GOBLIN_RELIC.get());
                    }).build());

    public static final RegistryObject<CreativeModeTab> ARMOR_TAB =
            CREATIVE_TABS.register("armor", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup." + MODID + ".armor"))
                    .icon(() -> new ItemStack(ModItems.VIBRANIUM_SHIELD.get()))
                    .displayItems((parameters, output) ->
                            ModItems.ITEMS.getEntries().stream()
                                    .filter(entry -> entry.getId().getPath().endsWith("_helmet")
                                            || entry.getId().getPath().endsWith("_chestplate")
                                            || entry.getId().getPath().endsWith("_leggings")
                                            || entry.getId().getPath().endsWith("_boots"))
                                    .forEach(entry -> output.accept(entry.get())))
                    .build());

    public static final RegistryObject<CreativeModeTab> EQUIPMENT_TAB =
            CREATIVE_TABS.register("equipment", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup." + MODID + ".equipment"))
                    .icon(() -> new ItemStack(ModItems.VIBRANIUM_SHIELD.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(ModItems.STORMBREAKER.get());
                        output.accept(ModItems.VIBRANIUM_SHIELD.get());
                    }).build());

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
