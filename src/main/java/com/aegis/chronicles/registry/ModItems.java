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
    public static final RegistryObject<Item> ULTRON_RELIC =
            ITEMS.register("ultron_relic", () -> new AbilityRelic(AbilityRelic.Power.ULTRON));
    public static final RegistryObject<Item> VENOM_RELIC =
            ITEMS.register("venom_relic", () -> new AbilityRelic(AbilityRelic.Power.VENOM));
    public static final RegistryObject<Item> MAGNETO_RELIC =
            ITEMS.register("magneto_relic", () -> new AbilityRelic(AbilityRelic.Power.MAGNETO));
    public static final RegistryObject<Item> STORM_RELIC =
            ITEMS.register("storm_relic", () -> new AbilityRelic(AbilityRelic.Power.STORM));
    public static final RegistryObject<Item> CAPTAIN_MARVEL_RELIC =
            ITEMS.register("captain_marvel_relic", () -> new AbilityRelic(AbilityRelic.Power.CAPTAIN_MARVEL));
    public static final RegistryObject<Item> ANT_MAN_RELIC =
            ITEMS.register("ant_man_relic", () -> new AbilityRelic(AbilityRelic.Power.ANT_MAN));
    public static final RegistryObject<Item> GREEN_GOBLIN_RELIC =
            ITEMS.register("green_goblin_relic", () -> new AbilityRelic(AbilityRelic.Power.GREEN_GOBLIN));
    public static final RegistryObject<Item> DEADPOOL_RELIC =
            ITEMS.register("deadpool_relic", () -> new AbilityRelic(AbilityRelic.Power.DEADPOOL));
    public static final RegistryObject<Item> VISION_RELIC =
            ITEMS.register("vision_relic", () -> new AbilityRelic(AbilityRelic.Power.VISION));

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
