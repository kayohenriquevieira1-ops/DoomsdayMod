package com.aegis.chronicles.entity;

import com.aegis.chronicles.registry.ModEntities;
import com.aegis.chronicles.registry.ModItems;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

/** Escudo com trajectória balística curta e retorno guiado ao proprietário. */
public class ThrownShield extends ThrowableItemProjectile {
    private boolean returning;
    private int hits;

    public ThrownShield(EntityType<? extends ThrownShield> type, Level level) {
        super(type, level);
    }

    public ThrownShield(Level level, LivingEntity owner) {
        super(ModEntities.THROWN_SHIELD.get(), owner, level);
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.VIBRANIUM_SHIELD.get();
    }

    @Override
    protected float getGravity() {
        return returning ? 0.0F : 0.025F;
    }

    @Override
    public void tick() {
        if (!level().isClientSide) {
            Entity owner = getOwner();
            if (!(owner instanceof Player) || !owner.isAlive() || owner.level() != level()) {
                spawnAtLocation(getItem().copy());
                discard();
                return;
            }
            if (tickCount > 18 || hits >= 2) {
                returning = true;
            }
            if (returning) {
                Vec3 toOwner = owner.getEyePosition().subtract(position());
                if (toOwner.length() < 1.6D) {
                    giveBack((Player) owner);
                    return;
                }
                Vec3 desired = toOwner.normalize().scale(1.65D);
                setDeltaMovement(getDeltaMovement().scale(0.35D).add(desired.scale(0.65D)));
                hurtMarked = true;
            }
        }
        super.tick();
    }

    private void giveBack(Player player) {
        ItemStack stack = getItem().copy();
        if (!player.getInventory().add(stack)) {
            player.drop(stack, false);
        }
        level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.TRIDENT_RETURN, SoundSource.PLAYERS, 1.0F, 1.0F);
        discard();
    }

    @Override
    protected boolean canHitEntity(Entity target) {
        return target != getOwner() && super.canHitEntity(target);
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        if (!level().isClientSide) {
            result.getEntity().hurt(damageSources().thrown(this, getOwner()), 7.0F);
            hits++;
            returning = hits >= 2;
            if (!returning) {
                Vec3 reflected = getDeltaMovement().normalize().scale(-0.85D);
                setDeltaMovement(reflected.x, Math.max(0.12D, reflected.y), reflected.z);
                hasImpulse = true;
            }
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        if (!level().isClientSide) {
            returning = true;
        }
    }
}
