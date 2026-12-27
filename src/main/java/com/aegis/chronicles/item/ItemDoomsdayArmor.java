package com.aegis.chronicles.item;

import com.aegis.chronicles.client.ArmorClientExtensions;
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

    @Override
    @OnlyIn(Dist.CLIENT)
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new ArmorClientExtensions());
    }

    /**
     * Todas as peças de um conjunto partilham o mesmo atlas Skin 64x64.
     * O modelo personalizado trata da separação entre cabeça, tronco e pernas.
     */
    @Override
    @OnlyIn(Dist.CLIENT)
    public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, String type) {
        String textureName = switch (heroSet) {
            case DOOM -> "doom";
            case IRON_MAN -> "ironman";
            case CAPTAIN -> "captain";
            case THOR -> "thor";
        };
        return "aegischronicles:textures/models/armor/" + textureName + "_suit.png";
    }

    /** Retorna o conjunto completo vestido pelo jogador, ou null. */
    public static HeroSet fullSet(Player player) {
        HeroSet found = null;
        EquipmentSlot[] slots = {
                EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
        };

        for (EquipmentSlot slot : slots) {
            Item item = player.getItemBySlot(slot).getItem();
            if (!(item instanceof ItemDoomsdayArmor armor)) {
                return null;
            }
            if (found != null && found != armor.heroSet) {
                return null;
            }
            found = armor.heroSet;
        }
        return found;
    }
}
