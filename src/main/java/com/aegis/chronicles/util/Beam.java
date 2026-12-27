package com.aegis.chronicles.util;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class Beam {
    private Beam() {
    }

    /** Primeiro bloco ou criatura na linha de visão do jogador. */
    public static HitResult trace(Player player, double range) {
        Vec3 start = player.getEyePosition();
        HitResult block = player.pick(range, 1.0F, false);
        Vec3 end = block.getLocation();
        EntityHitResult entity = ProjectileUtil.getEntityHitResult(player.level(), player, start, end,
                player.getBoundingBox().expandTowards(end.subtract(start)).inflate(1.0D),
                target -> target instanceof LivingEntity && target.isAlive()
                        && !target.isSpectator() && target != player);
        return entity != null ? entity : block;
    }

    /** Feixe visível para todos os clientes próximos, com impacto e dano no servidor. */
    public static void fire(ServerPlayer player, ParticleOptions particle, SoundEvent sound,
                            float damage, double range) {
        ServerLevel level = player.serverLevel();
        HitResult hit = trace(player, range);
        Vec3 start = player.getEyePosition().add(player.getLookAngle().scale(0.45D))
                .add(0.0D, -0.18D, 0.0D);
        Vec3 end = hit.getType() == HitResult.Type.MISS
                ? start.add(player.getLookAngle().scale(range))
                : hit instanceof EntityHitResult
                    ? ((EntityHitResult) hit).getEntity().getBoundingBox().getCenter()
                    : hit.getLocation();

        Vec3 delta = end.subtract(start);
        double length = delta.length();
        int points = Math.max(1, (int) (length * 4.0D));
        for (int i = 0; i <= points; i++) {
            Vec3 point = start.add(delta.scale((double) i / points));
            level.sendParticles(particle, point.x, point.y, point.z, 2,
                    0.025D, 0.025D, 0.025D, 0.0D);
        }
        level.sendParticles(ParticleTypes.FLASH, end.x, end.y, end.z, 1, 0, 0, 0, 0);
        level.sendParticles(ParticleTypes.CRIT, end.x, end.y, end.z, 10,
                0.22D, 0.22D, 0.22D, 0.08D);

        if (hit instanceof EntityHitResult entityHit) {
            entityHit.getEntity().hurt(player.damageSources().indirectMagic(player, player), damage);
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                sound, SoundSource.PLAYERS, 1.0F, 1.0F);
    }
}
