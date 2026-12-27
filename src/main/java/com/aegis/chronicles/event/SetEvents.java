package com.aegis.chronicles.event;

import com.aegis.chronicles.item.HeroSet;
import com.aegis.chronicles.item.ItemDoomsdayArmor;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class SetEvents {
    // Marca que o voo foi dado pelo mod, para nao tirar voo vindo de outra fonte
    private static final String FLIGHT_TAG = "aegischronicles_flight";

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer)) {
            return;
        }
        ServerPlayer player = (ServerPlayer) event.player;
        HeroSet set = ItemDoomsdayArmor.fullSet(player);
        if (set != null) {
            set.tick(player);
        }
        updateFlight(player, set == HeroSet.IRON_MAN);
    }

    private void updateFlight(ServerPlayer player, boolean suited) {
        if (player.isCreative() || player.isSpectator()) {
            return;
        }
        if (suited) {
            if (!player.getAbilities().mayfly) {
                player.getAbilities().mayfly = true;
                player.getPersistentData().putBoolean(FLIGHT_TAG, true);
                player.onUpdateAbilities();
            }
        } else if (player.getPersistentData().getBoolean(FLIGHT_TAG)) {
            player.getAbilities().mayfly = false;
            player.getAbilities().flying = false;
            player.getPersistentData().remove(FLIGHT_TAG);
            player.onUpdateAbilities();
        }
    }

    @SubscribeEvent
    public void onAttack(LivingAttackEvent event) {
        if (!(event.getEntity() instanceof Player)) {
            return;
        }
        HeroSet set = ItemDoomsdayArmor.fullSet((Player) event.getEntity());
        boolean doomImmune = set == HeroSet.DOOM
                && (event.getSource().is(DamageTypeTags.IS_FIRE)
                || event.getSource().is(DamageTypeTags.IS_EXPLOSION));
        boolean thorImmune = set == HeroSet.THOR && event.getSource().is(DamageTypeTags.IS_LIGHTNING);
        if (doomImmune || thorImmune) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onFall(LivingFallEvent event) {
        if (event.getEntity() instanceof Player
                && ItemDoomsdayArmor.fullSet((Player) event.getEntity()) == HeroSet.IRON_MAN) {
            event.setCanceled(true);
        }
    }
}
