package com.aegis.chronicles.client;

import com.aegis.chronicles.item.HeroSet;
import com.aegis.chronicles.item.ItemDoomsdayArmor;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

@OnlyIn(Dist.CLIENT)
public class ArmorClientExtensions implements IClientItemExtensions {
    // Cada item de armadura mantém o seu próprio modelo e o seu próprio EquipmentSlot.
    private AegisArmorModel<LivingEntity> model;

    @Override
    public HumanoidModel<?> getHumanoidArmorModel(LivingEntity entity, ItemStack stack,
                                                  EquipmentSlot slot, HumanoidModel<?> original) {
        if (model == null) {
            HeroSet set = ((ItemDoomsdayArmor) stack.getItem()).heroSet();
            boolean hasCloak = set == HeroSet.DOOM || set == HeroSet.THOR;
            model = new AegisArmorModel<>(slot, hasCloak);
        }

        model.setupAnim(entity,
                entity.walkAnimation.position(1.0F),
                entity.walkAnimation.speed(1.0F),
                entity.tickCount,
                entity.getYRot(),
                entity.getXRot());
        return model;
    }
}
