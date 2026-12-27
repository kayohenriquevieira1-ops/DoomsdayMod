package com.doomsday.mod.item;

import com.doomsday.mod.DoomsdayMod;
import com.doomsday.mod.client.ArmorClientExtensions;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

import java.util.function.Consumer;

public class ItemDoomsdayArmor extends ArmorItem {
    private final HeroSet heroSet;

    public ItemDoomsdayArmor(HeroSet heroSet, ArmorItem.Type type) {
        super(heroSet.material(), type, new Item.Properties().fireResistant());
        this.heroSet = heroSet;
    }

    public HeroSet heroSet() {
        return heroSet;
    }

    // Chamado pelo construtor de Item: heroSet ainda e null aqui
    @Override
    @OnlyIn(Dist.CLIENT)
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new ArmorClientExtensions());
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, String type) {
        String name;
        switch (heroSet) {
            case DOOM: name = "doom"; break;
            case IRON_MAN: name = "ironman"; break;
            case CAPTAIN: name = "cap"; break;
            default: name = "thor"; break;
        }
        int layer = slot == EquipmentSlot.LEGS ? 2 : 1;
        return DoomsdayMod.MODID + ":textures/models/armor/" + name + "_layer_" + layer + ".png";
    }

    /** Retorna o conjunto completo vestido pelo jogador, ou null. */
    public static HeroSet fullSet(Player player) {
        HeroSet found = null;
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        for (EquipmentSlot slot : slots) {
            Item item = player.getItemBySlot(slot).getItem();
            if (!(item instanceof ItemDoomsdayArmor)) {
                return null;
            }
            HeroSet current = ((ItemDoomsdayArmor) item).heroSet;
            if (found != null && found != current) {
                return null;
            }
            found = current;
        }
        return found;
    }
}
