package com.doomsday.mod.client;

import com.doomsday.mod.item.ItemDoomsdayArmor;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

@OnlyIn(Dist.CLIENT)
public class ArmorClientExtensions implements IClientItemExtensions {
    // Um por item: cada item e exatamente um conjunto + uma peca
    private ModelMovieArmor model;

    @Override
    public HumanoidModel<?> getHumanoidArmorModel(LivingEntity entity, ItemStack stack,
                                                  EquipmentSlot slot, HumanoidModel<?> original) {
        ItemDoomsdayArmor item = (ItemDoomsdayArmor) stack.getItem();
        if (model == null) {
            model = ModelMovieArmor.create(item.heroSet(), item.getType());
        }
        model.animateCape(entity);
        return model;
    }
}
