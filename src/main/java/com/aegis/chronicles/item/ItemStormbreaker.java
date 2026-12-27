package com.aegis.chronicles.item;

import com.aegis.chronicles.entity.ThrownStormbreaker;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.level.Level;

/** Machado de combate; clique direito arremessa e a arma regressa ao jogador. */
public class ItemStormbreaker extends AxeItem {
    public ItemStormbreaker() {
        super(Tiers.NETHERITE, 7.0F, -3.0F, new Item.Properties().fireResistant().stacksTo(1));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(this)) {
            return InteractionResultHolder.fail(stack);
        }
        if (!level.isClientSide) {
            ThrownStormbreaker axe = new ThrownStormbreaker(level, player);
            axe.setItem(stack.copy());
            axe.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 1.8F, 0.15F);
            level.addFreshEntity(axe);
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.TRIDENT_THROW, SoundSource.PLAYERS, 1.0F, 0.7F);
            stack.shrink(1);
            player.getCooldowns().addCooldown(this, 28);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
