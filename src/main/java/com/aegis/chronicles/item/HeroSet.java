package com.aegis.chronicles.item;

import com.aegis.chronicles.entity.ThrownShield;
import com.aegis.chronicles.registry.ModItems;
import com.aegis.chronicles.util.Beam;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.HitResult;
import org.joml.Vector3f;

/** Habilidades de cada conjunto. A execução e validação ocorrem no servidor. */
public enum HeroSet {
    DOOM(DoomsdayArmorMaterial.DOOM) {
        @Override
        public void tick(ServerPlayer player) {
            player.clearFire();
        }

        @Override
        public int useAbility(ServerPlayer player) {
            Beam.fire(player, new DustParticleOptions(new Vector3f(0.12F, 1.0F, 0.28F), 1.8F),
                    SoundEvents.EVOKER_CAST_SPELL, 12.0F, 40.0D);
            return 28;
        }
    },
    IRON_MAN(DoomsdayArmorMaterial.IRON_MAN) {
        @Override
        public int useAbility(ServerPlayer player) {
            Beam.fire(player, new DustParticleOptions(new Vector3f(0.55F, 0.88F, 1.0F), 1.35F),
                    SoundEvents.FIREWORK_ROCKET_BLAST, 8.0F, 36.0D);
            player.serverLevel().sendParticles(net.minecraft.core.particles.ParticleTypes.END_ROD,
                    player.getX(), player.getY() + 1.0D, player.getZ(), 8,
                    0.18D, 0.18D, 0.18D, 0.025D);
            return 14;
        }
    },
    CAPTAIN(DoomsdayArmorMaterial.CAPTAIN) {
        @Override
        public void tick(ServerPlayer player) {
            buff(player, MobEffects.MOVEMENT_SPEED);
            buff(player, MobEffects.DAMAGE_RESISTANCE);
        }

        @Override
        public int useAbility(ServerPlayer player) {
            ItemStack shieldStack = new ItemStack(ModItems.VIBRANIUM_SHIELD.get());
            ThrownShield shield = new ThrownShield(player.serverLevel(), player);
            shield.setItem(shieldStack);
            shield.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 1.9F, 0.35F);
            player.serverLevel().addFreshEntity(shield);
            player.serverLevel().playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.TRIDENT_THROW, SoundSource.PLAYERS, 1.0F, 1.15F);
            return 45;
        }
    },
    THOR(DoomsdayArmorMaterial.THOR) {
        @Override
        public void tick(ServerPlayer player) {
            buff(player, MobEffects.DAMAGE_BOOST);
        }

        @Override
        public int useAbility(ServerPlayer player) {
            HitResult hit = Beam.trace(player, 48.0D);
            if (hit.getType() == HitResult.Type.MISS) {
                return 0;
            }
            LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(player.serverLevel());
            if (bolt == null) {
                return 0;
            }
            bolt.moveTo(hit.getLocation());
            bolt.setCause(player);
            player.serverLevel().addFreshEntity(bolt);
            player.serverLevel().sendParticles(net.minecraft.core.particles.ParticleTypes.ELECTRIC_SPARK,
                    hit.getLocation().x, hit.getLocation().y, hit.getLocation().z,
                    24, 0.7D, 0.7D, 0.7D, 0.12D);
            return 50;
        }
    };

    private final DoomsdayArmorMaterial material;

    HeroSet(DoomsdayArmorMaterial material) {
        this.material = material;
    }

    public DoomsdayArmorMaterial material() {
        return material;
    }

    public void tick(ServerPlayer player) {
    }

    /** Retorna a recarga em ticks; zero significa que a habilidade não foi executada. */
    public int useAbility(ServerPlayer player) {
        return 0;
    }

    private static void buff(ServerPlayer player, MobEffect effect) {
        if (player.tickCount % 20 == 0) {
            player.addEffect(new MobEffectInstance(effect, 60, 0, true, false));
        }
    }
}
