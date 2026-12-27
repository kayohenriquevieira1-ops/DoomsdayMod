package com.aegis.chronicles.network;

import com.aegis.chronicles.item.HeroSet;
import com.aegis.chronicles.item.ItemDoomsdayArmor;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Cliente -> servidor: "apertei a tecla". Sem imports de cliente; o servidor valida tudo. */
public class AbilityPacket {
    public void encode(FriendlyByteBuf buf) {
    }

    public static AbilityPacket decode(FriendlyByteBuf buf) {
        return new AbilityPacket();
    }

    public void handle(Supplier<NetworkEvent.Context> context) {
        ServerPlayer player = context.get().getSender();
        if (player == null || player.isSpectator() || !player.isAlive()) {
            return;
        }
        HeroSet set = ItemDoomsdayArmor.fullSet(player);
        if (set == null) {
            return;
        }
        Item chest = player.getItemBySlot(EquipmentSlot.CHEST).getItem();
        if (player.getCooldowns().isOnCooldown(chest)) {
            return;
        }
        int cooldown = set.useAbility(player);
        if (cooldown > 0) {
            player.getCooldowns().addCooldown(chest, cooldown);
        }
    }
}
