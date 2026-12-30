package com.eldenring.spells.spell.fx;

import com.eldenring.spells.registry.ModParticles;
import com.eldenring.spells.registry.ModSounds;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** 每次升段响起更高的共鸣，落剑时沿命中段向两侧溅射。 */
public final class CarianGrandeurFx {
    private CarianGrandeurFx() {}

    public static void charge(ServerLevel level, LivingEntity caster, int stage) {
        level.playSound(null, caster.blockPosition(), ModSounds.SPELL_CAST_START.get(),
                SoundSource.PLAYERS, 1.1f, 0.85f + stage * 0.25f);
        level.sendParticles(ModParticles.CARIAN_SPARK.get(), caster.getX(), caster.getEyeY() + 0.45,
                caster.getZ(), 8 + 8 * stage, 0.35, 0.45, 0.35, 0.065);
    }

    public static void impact(ServerLevel level, LivingEntity caster, Vec3 forward, double length, double width, int stage) {
        level.playSound(null, caster.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.3f, 0.75f);
        level.playSound(null, caster.blockPosition(), SoundEvents.TRIDENT_THUNDER.value(), SoundSource.PLAYERS,
                0.4f + 0.15f * stage, 1.6f - stage * 0.2f);
        for (double distance = 0.45; distance <= length; distance += 0.35) {
            Vec3 point = caster.position().add(forward.scale(distance)).add(0, 0.16, 0);
            level.sendParticles(ModParticles.CARIAN_GLOW.get(), point.x, point.y, point.z, 1, 0.08, 0.12, 0.08, 0.01);
            level.sendParticles(ModParticles.CARIAN_SHARD.get(), point.x, point.y, point.z, 3 + stage,
                    Math.abs(forward.z) * width * 0.45, 0.16, Math.abs(forward.x) * width * 0.45, 0.11);
        }
    }
}
