package com.aegis.chronicles.item;

import com.aegis.chronicles.util.Beam;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import org.joml.Vector3f;

/** Habilidades de cada conjunto. Tudo aqui roda somente no servidor. */
public enum HeroSet {
    DOOM(DoomsdayArmorMaterial.DOOM) {
        @Override
        public void tick(ServerPlayer player) {
            player.clearFire();
        }

        @Override
        public int useAbility(ServerPlayer player) {
            Beam.fire(player, new DustParticleOptions(new Vector3f(0.1F, 0.9F, 0.2F), 1.5F),
                    SoundEvents.EVOKER_CAST_SPELL, 10.0F);
            return 30;
        }
    },
    IRON_MAN(DoomsdayArmorMaterial.IRON_MAN) {
        @Override
        public int useAbility(ServerPlayer player) {
            if (!player.getMainHandItem().isEmpty()) {
                return 0; // repulsor sai da palma: precisa da mao livre
            }
            Beam.fire(player, new DustParticleOptions(new Vector3f(0.6F, 0.9F, 1.0F), 1.0F),
                    SoundEvents.FIREWORK_ROCKET_BLAST, 7.0F);
            return 15;
        }
    },
    CAPTAIN(DoomsdayArmorMaterial.CAPTAIN) {
        @Override
        public void tick(ServerPlayer player) {
            buff(player, MobEffects.MOVEMENT_SPEED);
            buff(player, MobEffects.DAMAGE_RESISTANCE);
        }
    },
    THOR(DoomsdayArmorMaterial.THOR) {
        @Override
        public void tick(ServerPlayer player) {
            buff(player, MobEffects.DAMAGE_BOOST);
        }
    };

    private final DoomsdayArmorMaterial material;

    HeroSet(DoomsdayArmorMaterial material) {
        this.material = material;
    }

    public DoomsdayArmorMaterial material() {
        return material;
    }

    /** Chamado a cada tick com o set completo. */
    public void tick(ServerPlayer player) {
    }

    /** Habilidade da tecla. Retorna a recarga em ticks (0 = nada aconteceu). */
    public int useAbility(ServerPlayer player) {
        return 0;
    }

    private static void buff(ServerPlayer player, MobEffect effect) {
        if (player.tickCount % 20 == 0) {
            player.addEffect(new MobEffectInstance(effect, 60, 0, true, false));
        }
    }
}
