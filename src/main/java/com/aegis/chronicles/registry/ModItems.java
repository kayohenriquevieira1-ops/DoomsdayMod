package com.aegis.chronicles.registry;

import com.aegis.chronicles.DoomsdayMod;
import com.aegis.chronicles.item.AbilityRelic;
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

    public static final RegistryObject<Item> HULK_RELIC =
            ITEMS.register("hulk_relic", () -> new AbilityRelic(AbilityRelic.Power.HULK_SMASH));
    public static final RegistryObject<Item> SPIDER_MAN_RELIC =
            ITEMS.register("spider_man_relic", () -> new AbilityRelic(AbilityRelic.Power.SPIDER_WEB));
    public static final RegistryObject<Item> BLACK_PANTHER_RELIC =
            ITEMS.register("black_panther_relic", () -> new AbilityRelic(AbilityRelic.Power.BLACK_PANTHER));
    public static final RegistryObject<Item> DOCTOR_STRANGE_RELIC =
            ITEMS.register("doctor_strange_relic", () -> new AbilityRelic(AbilityRelic.Power.DOCTOR_STRANGE));
    public static final RegistryObject<Item> SCARLET_WITCH_RELIC =
            ITEMS.register("scarlet_witch_relic", () -> new AbilityRelic(AbilityRelic.Power.SCARLET_WITCH));
    public static final RegistryObject<Item> WOLVERINE_RELIC =
            ITEMS.register("wolverine_relic", () -> new AbilityRelic(AbilityRelic.Power.WOLVERINE));
    public static final RegistryObject<Item> THANOS_RELIC =
            ITEMS.register("thanos_relic", () -> new AbilityRelic(AbilityRelic.Power.THANOS));
    public static final RegistryObject<Item> LOKI_RELIC =
            ITEMS.register("loki_relic", () -> new AbilityRelic(AbilityRelic.Power.LOKI));

    static {
        for (HeroSet set : HeroSet.values()) {
            for (ArmorItem.Type type : ArmorItem.Type.values()) {
                ITEMS.register(set.name().toLowerCase(Locale.ROOT) + "_" + type.getName(),
                        () -> new ItemDoomsdayArmor(set, type));
            }
        }
    }

    private ModItems() {}
}
