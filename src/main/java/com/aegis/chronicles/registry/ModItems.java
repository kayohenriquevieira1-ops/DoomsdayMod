package com.aegis.chronicles.registry;

import com.aegis.chronicles.DoomsdayMod;
import com.aegis.chronicles.item.HeroSet;
import com.aegis.chronicles.item.ItemDoomsdayArmor;
import com.aegis.chronicles.item.ItemStormbreaker;
import com.aegis.chronicles.item.ItemVibraniumShield;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.Locale;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, DoomsdayMod.MODID);

    public static final RegistryObject<Item> STORMBREAKER =
            ITEMS.register("stormbreaker", ItemStormbreaker::new);
    public static final RegistryObject<Item> VIBRANIUM_SHIELD =
            ITEMS.register("vibranium_shield", ItemVibraniumShield::new);

    static {
        for (HeroSet set : HeroSet.values()) {
            for (ArmorItem.Type type : ArmorItem.Type.values()) {
                ITEMS.register(set.name().toLowerCase(Locale.ROOT) + "_" + type.getName(),
                        () -> new ItemDoomsdayArmor(set, type));
            }
        }
    }

    private ModItems() {
    }
}
