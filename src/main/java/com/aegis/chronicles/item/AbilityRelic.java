package com.aegis.chronicles.item;

import com.aegis.chronicles.util.Beam;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import org.joml.Vector3f;

/**
 * Relíquias de herói: cada item representa um personagem e executa a habilidade no servidor.
 * A validação e os efeitos nunca dependem do cliente.
 */
public class AbilityRelic extends Item {
    public enum Power {
        HULK_SMASH(50), SPIDER_WEB(35), BLACK_PANTHER(30), DOCTOR_STRANGE(25),
        SCARLET_WITCH(30), WOLVERINE(40), THANOS(60), LOKI(45), ULTRON(35),
        VENOM(40), MAGNETO(35), STORM(55), CAPTAIN_MARVEL(45), ANT_MAN(35),
        GREEN_GOBLIN(45), DEADPOOL(50), VISION(40);

        private final int cooldown;
        Power(int cooldown) { this.cooldown = cooldown; }
    }

    private final Power power;

    public AbilityRelic(Power power) {
        super(new Item.Properties().stacksTo(1).fireResistant());
        this.power = power;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
        if (player.getCooldowns().isOnCooldown(this)) {
            return InteractionResultHolder.fail(stack);
        }

        boolean activated = activate(serverPlayer);
        if (activated) {
            player.getCooldowns().addCooldown(this, power.cooldown);
        }
        return activated
                ? InteractionResultHolder.sidedSuccess(stack, level.isClientSide)
                : InteractionResultHolder.pass(stack);
    }

    private boolean activate(ServerPlayer player) {
        switch (power) {
            case HULK_SMASH -> {
                var level = player.serverLevel();
                var centre = player.position();
                for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class,
                        player.getBoundingBox().inflate(5.0D),
                        entity -> entity != player && entity.isAlive())) {
                    target.hurt(player.damageSources().playerAttack(player), 9.0F);
                    var push = target.position().subtract(centre).normalize().scale(1.35D);
                    target.push(push.x, 0.75D, push.z);
                    target.hurtMarked = true;
                }
                level.playSound(null, player.blockPosition(), SoundEvents.GENERIC_EXPLODE,
                        net.minecraft.sounds.SoundSource.PLAYERS, 1.0F, 0.65F);
                level.sendParticles(net.minecraft.core.particles.ParticleTypes.EXPLOSION,
                        player.getX(), player.getY(), player.getZ(), 3, 1.5D, 0.2D, 1.5D, 0.0D);
            }
            case SPIDER_WEB -> {
                HitResult hit = Beam.trace(player, 24.0D);
                if (!(hit instanceof EntityHitResult entityHit)) return false;
                if (!(entityHit.getEntity() instanceof LivingEntity target)) return false;
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 160, 4));
                target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 160, 1));
                player.serverLevel().sendParticles(net.minecraft.core.particles.ParticleTypes.SNOWFLAKE,
                        target.getX(), target.getY() + target.getBbHeight() * 0.5D, target.getZ(),
                        35, 0.5D, 0.6D, 0.5D, 0.02D);
                player.playSound(SoundEvents.FISHING_BOBBER_THROW, 1.0F, 1.4F);
            }
            case BLACK_PANTHER -> {
                var look = player.getLookAngle();
                player.setDeltaMovement(look.x * 1.65D, Math.max(0.25D, look.y * 0.6D), look.z * 1.65D);
                player.hurtMarked = true;
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 80, 1));
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 100, 1));
                player.serverLevel().sendParticles(new DustParticleOptions(new Vector3f(0.12F, 0.08F, 0.18F), 1.5F),
                        player.getX(), player.getY() + 1.0D, player.getZ(), 24, 0.45D, 0.6D, 0.45D, 0.02D);
            }
            case DOCTOR_STRANGE -> Beam.fire(player,
                    new DustParticleOptions(new Vector3f(1.0F, 0.42F, 0.05F), 1.35F),
                    SoundEvents.EVOKER_CAST_SPELL, 8.0F);
            case SCARLET_WITCH -> Beam.fire(player,
                    new DustParticleOptions(new Vector3f(0.85F, 0.04F, 0.16F), 1.8F),
                    SoundEvents.WITCH_CELEBRATE, 10.0F);
            case WOLVERINE -> {
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 240, 1));
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 160, 1));
                player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 1));
                player.serverLevel().sendParticles(new DustParticleOptions(new Vector3f(0.85F, 0.72F, 0.2F), 1.2F),
                        player.getX(), player.getY() + 1.0D, player.getZ(), 28, 0.45D, 0.7D, 0.45D, 0.03D);
                player.playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.0F, 0.7F);
            }
            case THANOS -> {
                var level = player.serverLevel();
                for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class,
                        player.getBoundingBox().inflate(8.0D),
                        entity -> entity != player && entity.isAlive())) {
                    target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 120, 2));
                    target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 160, 1));
                    target.hurt(player.damageSources().indirectMagic(player, player), 5.0F);
                }
                level.sendParticles(new DustParticleOptions(new Vector3f(0.95F, 0.62F, 0.08F), 2.0F),
                        player.getX(), player.getY() + 1.0D, player.getZ(), 65, 3.0D, 1.5D, 3.0D, 0.04D);
                player.playSound(SoundEvents.BEACON_POWER_SELECT, 1.0F, 0.55F);
            }
            case LOKI -> {
                player.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 160, 0));
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 160, 1));
                player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 200, 0));
                player.serverLevel().sendParticles(new DustParticleOptions(new Vector3f(0.1F, 0.8F, 0.35F), 1.4F),
                        player.getX(), player.getY() + 1.0D, player.getZ(), 32, 0.5D, 0.8D, 0.5D, 0.025D);
                player.playSound(SoundEvents.ENDERMAN_TELEPORT, 0.8F, 1.3F);
            }
            case ULTRON -> Beam.fire(player,
                    new DustParticleOptions(new Vector3f(0.25F, 0.95F, 0.45F), 1.5F),
                    SoundEvents.BEACON_ACTIVATE, 9.0F);
            case VENOM -> {
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 220, 1));
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 180, 1));
                player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 120, 1));
                player.serverLevel().sendParticles(new DustParticleOptions(new Vector3f(0.03F, 0.03F, 0.05F), 1.8F),
                        player.getX(), player.getY() + 1.0D, player.getZ(), 38, 0.6D, 0.8D, 0.6D, 0.02D);
            }
            case MAGNETO -> {
                HitResult hit = Beam.trace(player, 28.0D);
                if (!(hit instanceof EntityHitResult entityHit)
                        || !(entityHit.getEntity() instanceof LivingEntity target)) return false;
                var force = target.position().subtract(player.position()).normalize().scale(1.8D);
                target.push(force.x, 0.8D, force.z);
                target.hurtMarked = true;
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 1));
                player.serverLevel().sendParticles(new DustParticleOptions(new Vector3f(0.75F, 0.12F, 0.85F), 1.6F),
                        target.getX(), target.getY() + 1.0D, target.getZ(), 30, 0.4D, 0.6D, 0.4D, 0.03D);
                player.playSound(SoundEvents.BEACON_POWER_SELECT, 1.0F, 1.4F);
            }
            case STORM -> {
                HitResult hit = Beam.trace(player, 36.0D);
                if (hit.getType() == HitResult.Type.MISS) return false;
                var bolt = net.minecraft.world.entity.EntityType.LIGHTNING_BOLT.create(player.serverLevel());
                if (bolt == null) return false;
                bolt.moveTo(hit.getLocation());
                bolt.setCause(player);
                player.serverLevel().addFreshEntity(bolt);
                player.playSound(SoundEvents.LIGHTNING_BOLT_THUNDER, 1.0F, 1.0F);
            }
            case CAPTAIN_MARVEL -> {
                player.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 45, 1));
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 180, 2));
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 120, 1));
                player.serverLevel().sendParticles(new DustParticleOptions(new Vector3f(1.0F, 0.7F, 0.08F), 1.8F),
                        player.getX(), player.getY() + 1.0D, player.getZ(), 48, 0.6D, 0.8D, 0.6D, 0.025D);
            }
            case ANT_MAN -> {
                player.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 100, 0));
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 160, 2));
                player.addEffect(new MobEffectInstance(MobEffects.JUMP, 160, 1));
                player.playSound(SoundEvents.ENDERMAN_TELEPORT, 0.8F, 1.7F);
                player.serverLevel().sendParticles(new DustParticleOptions(new Vector3f(0.85F, 0.2F, 0.12F), 1.1F),
                        player.getX(), player.getY() + 0.5D, player.getZ(), 22, 0.25D, 0.4D, 0.25D, 0.02D);
            }
            case GREEN_GOBLIN -> {
                var level = player.serverLevel();
                for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class,
                        player.getBoundingBox().inflate(5.0D),
                        entity -> entity != player && entity.isAlive())) {
                    target.hurt(player.damageSources().playerAttack(player), 7.0F);
                    var push = target.position().subtract(player.position()).normalize().scale(1.5D);
                    target.push(push.x, 0.65D, push.z);
                    target.hurtMarked = true;
                }
                level.sendParticles(net.minecraft.core.particles.ParticleTypes.FLAME,
                        player.getX(), player.getY() + 0.5D, player.getZ(), 55, 2.2D, 0.8D, 2.2D, 0.03D);
                player.playSound(SoundEvents.GENERIC_EXPLODE, 1.0F, 1.2F);
            }
            case DEADPOOL -> {
                player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 260, 2));
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 180, 1));
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 100, 0));
                player.playSound(SoundEvents.PLAYER_LEVELUP, 0.65F, 1.2F);
            }
            case VISION -> {
                player.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 120, 0));
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 160, 1));
                player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 180, 0));
                player.serverLevel().sendParticles(new DustParticleOptions(new Vector3f(0.85F, 0.15F, 0.18F), 1.5F),
                        player.getX(), player.getY() + 1.0D, player.getZ(), 32, 0.45D, 0.7D, 0.45D, 0.025D);
            }
        }
        return true;
    }
}
