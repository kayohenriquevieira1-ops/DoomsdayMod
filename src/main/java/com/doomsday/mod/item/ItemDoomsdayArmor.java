package com.doomsday.mod.item;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;

public class ItemDoomsdayArmor extends ArmorItem {
    private final HeroSet heroSet;

    public ItemDoomsdayArmor(HeroSet heroSet, ArmorItem.Type type) {
        super(heroSet.material(), type, new Item.Properties().fireResistant());
        this.heroSet = heroSet;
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
