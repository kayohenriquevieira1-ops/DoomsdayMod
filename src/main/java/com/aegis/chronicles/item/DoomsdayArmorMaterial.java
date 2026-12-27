package com.aegis.chronicles.item;

import com.aegis.chronicles.DoomsdayMod;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;

public enum DoomsdayArmorMaterial implements ArmorMaterial {
    DOOM("doom"),
    IRON_MAN("iron_man"),
    CAPTAIN("captain"),
    THOR("thor");

    private final String id;

    DoomsdayArmorMaterial(String id) {
        this.id = id;
    }

    @Override
    public int getDurabilityForType(ArmorItem.Type type) {
        switch (type) {
            case HELMET: return 407;
            case CHESTPLATE: return 592;
            case LEGGINGS: return 555;
            default: return 481;
        }
    }

    @Override
    public int getDefenseForType(ArmorItem.Type type) {
        switch (type) {
            case CHESTPLATE: return 8;
            case LEGGINGS: return 6;
            default: return 3;
        }
    }

    @Override
    public int getEnchantmentValue() {
        return 15;
    }

    @Override
    public SoundEvent getEquipSound() {
        return SoundEvents.ARMOR_EQUIP_NETHERITE;
    }

    @Override
    public Ingredient getRepairIngredient() {
        return Ingredient.of(Items.NETHERITE_INGOT);
    }

    // Define a textura: textures/models/armor/<id>_layer_1.png e _layer_2.png
    @Override
    public String getName() {
        return DoomsdayMod.MODID + ":" + id;
    }

    @Override
    public float getToughness() {
        return 3.0F;
    }

    @Override
    public float getKnockbackResistance() {
        return 0.1F;
    }
}
