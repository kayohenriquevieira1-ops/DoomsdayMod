package com.aegis.chronicles.util;

import net.minecraft.core.particles.ParticleOptions;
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

    /** Primeiro bloco ou criatura na mira do jogador. */
    public static HitResult trace(Player player, double range) {
        Vec3 start = player.getEyePosition();
        HitResult block = player.pick(range, 1.0F, false);
        Vec3 end = block.getLocation();
        EntityHitResult entity = ProjectileUtil.getEntityHitResult(player.level(), player, start, end,
                player.getBoundingBox().expandTowards(end.subtract(start)).inflate(1.0D),
                target -> target instanceof LivingEntity && target.isAlive() && !target.isSpectator());
        return entity != null ? entity : block;
    }

    public static void fire(ServerPlayer player, ParticleOptions particle, SoundEvent sound, float damage) {
        ServerLevel level = player.serverLevel();
        HitResult hit = trace(player, 32.0D);
        Vec3 start = player.getEyePosition().add(0.0D, -0.3D, 0.0D);
        Vec3 end = hit instanceof EntityHitResult
                ? ((EntityHitResult) hit).getEntity().getBoundingBox().getCenter()
                : hit.getLocation();
        Vec3 step = end.subtract(start);
        int points = (int) (step.length() * 3.0D);
        for (int i = 2; i <= points; i++) {
            Vec3 p = start.add(step.scale((double) i / points));
            level.sendParticles(particle, p.x, p.y, p.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
        if (hit instanceof EntityHitResult) {
            ((EntityHitResult) hit).getEntity()
                    .hurt(player.damageSources().indirectMagic(player, player), damage);
        }
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                sound, SoundSource.PLAYERS, 1.0F, 1.0F);
    }
}
