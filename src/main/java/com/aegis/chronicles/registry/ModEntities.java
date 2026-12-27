package com.aegis.chronicles.registry;

import com.aegis.chronicles.DoomsdayMod;
import com.aegis.chronicles.entity.ThrownShield;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, DoomsdayMod.MODID);

    public static final RegistryObject<EntityType<ThrownShield>> THROWN_SHIELD =
            ENTITIES.register("thrown_shield", () -> EntityType.Builder
                    .<ThrownShield>of(ThrownShield::new, MobCategory.MISC)
                    .sized(0.6F, 0.2F)
                    .clientTrackingRange(6)
                    .updateInterval(1)
                    .build("thrown_shield"));

    private ModEntities() {
    }
}
