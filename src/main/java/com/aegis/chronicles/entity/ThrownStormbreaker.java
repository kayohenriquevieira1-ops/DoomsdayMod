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

/** Stormbreaker arremessada com gravidade, impacto e retorno magnético. */
public class ThrownStormbreaker extends ThrowableItemProjectile {
    private boolean returning;

    public ThrownStormbreaker(EntityType<? extends ThrownStormbreaker> type, Level level) {
        super(type, level);
    }

    public ThrownStormbreaker(Level level, LivingEntity owner) {
        super(ModEntities.THROWN_STORMBREAKER.get(), owner, level);
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.STORMBREAKER.get();
    }

    @Override
    protected float getGravity() {
        return returning ? 0.0F : 0.035F;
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
            if (tickCount > 22) {
                returning = true;
            }
            if (returning) {
                Vec3 toOwner = owner.getEyePosition().subtract(position());
                if (toOwner.length() < 1.7D) {
                    ItemStack stack = getItem().copy();
                    if (!((Player) owner).getInventory().add(stack)) {
                        owner.spawnAtLocation(stack);
                    }
                    level().playSound(null, owner.getX(), owner.getY(), owner.getZ(),
                            SoundEvents.TRIDENT_RETURN, SoundSource.PLAYERS, 0.9F, 0.8F);
                    discard();
                    return;
                }
                setDeltaMovement(toOwner.normalize().scale(1.75D));
                hurtMarked = true;
            }
        }
        super.tick();
    }

    @Override
    protected boolean canHitEntity(Entity target) {
        return target != getOwner() && super.canHitEntity(target);
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        if (!level().isClientSide) {
            result.getEntity().hurt(damageSources().thrown(this, getOwner()), 11.0F);
            level().playSound(null, getX(), getY(), getZ(),
                    SoundEvents.TRIDENT_HIT, SoundSource.PLAYERS, 1.0F, 0.75F);
            returning = true;
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        if (!level().isClientSide) {
            level().playSound(null, getX(), getY(), getZ(),
                    SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 0.45F, 1.4F);
            returning = true;
        }
    }
}
