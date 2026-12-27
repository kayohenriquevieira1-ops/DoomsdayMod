package com.doomsday.mod.client;

import com.doomsday.mod.item.HeroSet;
import com.doomsday.mod.item.ItemDoomsdayArmor;
import net.minecraft.client.Minecraft;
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
    private AegisArmorModel<LivingEntity> model;

    @Override
    public HumanoidModel<?> getHumanoidArmorModel(LivingEntity entity, ItemStack stack,
                                                  EquipmentSlot slot, HumanoidModel<?> original) {
        if (model == null) {
            HeroSet set = ((ItemDoomsdayArmor) stack.getItem()).heroSet();
            model = new AegisArmorModel<>(slot, set == HeroSet.DOOM || set == HeroSet.THOR);
        }
        // A camada de armadura nao chama setupAnim; o Forge copia a pose logo depois
        float partial = Minecraft.getInstance().getFrameTime();
        model.setupAnim(entity, entity.walkAnimation.position(partial), entity.walkAnimation.speed(partial),
                entity.tickCount + partial, 0.0F, 0.0F);
        return model;
    }
}
