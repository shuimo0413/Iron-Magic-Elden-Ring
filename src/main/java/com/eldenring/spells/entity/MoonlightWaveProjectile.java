package com.eldenring.spells.entity;

import com.eldenring.spells.registry.ModEntities;
import com.eldenring.spells.registry.ModSpells;
import com.eldenring.spells.registry.ModParticles;
import com.eldenring.spells.spell.combat.GlintstoneArcCombat;
import com.eldenring.spells.spell.helper.FrostHelper;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.damage.DamageSources;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;

/** 共用亚杜拉月牙的扫掠、去重和碎裂效果。剑气仅结霜，不触发近战冰牢或清除无敌帧。 */
public final class MoonlightWaveProjectile extends AdulasMoonbladeWaveProjectile {
    public MoonlightWaveProjectile(EntityType<? extends MoonlightWaveProjectile> type, Level level) {
        super(type, level);
        setPierceLevel(3);
    }

    public MoonlightWaveProjectile(Level level, LivingEntity shooter) {
        this(ModEntities.MOONLIGHT_WAVE.get(), level);
        setOwner(shooter);
    }

    @Override protected AbstractSpell damageSourceSpell() { return ModSpells.MOONLIGHT_GREATSWORD.get(); }
    @Override protected float flightSpeed() { return 1.25f; }
    @Override protected double maxRangeBlocks() { return 24; }

    @Override
    public float currentHalfWidthBlocks(float partialTicks) {
        return 1.5f + Mth.clamp((tickCount + partialTicks) / 6f, 0, 1);
    }

    @Override
    public void trailParticles() {
        if (!level().isClientSide) return;
        var basis = GlintstoneArcCombat.ArcBasis.fromFlightDirection(resolveFlightDirection());
        float radius = GlintstoneArcCombat.crescentOuterRadius(currentHalfWidthBlocks(0));
        double halfAngle = Math.toRadians(GlintstoneArcCombat.CRESCENT_HALF_ANGLE_DEGREES);
        // 沿贴图弧线均匀撒细冰晶，首帧避开眼前的大颗粒。
        for (int i = 0; i < 12; i++) {
            double angle = halfAngle * ((i + random.nextDouble()) / 6 - 1);
            var edge = position().add(basis.forward().scale(radius * (Math.cos(angle) - 1)))
                    .add(basis.right().scale(radius * Math.sin(angle)));
            var drift = basis.up().scale((random.nextDouble() - 0.5) * 0.16)
                    .add(basis.right().scale(Math.sin(angle) * 0.065));
            var particle = switch (i % 6) {
                case 0 -> ModParticles.FROST_SHARD;
                case 3 -> tickCount > 2 ? ModParticles.FROST_MIST : ModParticles.FROST_MOTE;
                case 1, 4 -> ModParticles.FROST_SPARKLE;
                default -> ModParticles.FROST_MOTE;
            };
            level().addParticle(particle.get(), edge.x, edge.y, edge.z, drift.x, drift.y, drift.z);
        }
    }

    @Override
    public boolean isValidWaveTarget(Entity target) {
        Entity owner = getOwner();
        if (!(target instanceof LivingEntity) || target == owner || owner == null
                || owner.isAlliedTo(target) || !super.isValidWaveTarget(target)) return false;
        // 月牙两端扫到墙角时，不让宽判定穿过掩体。
        return level().clip(new ClipContext(position(), target.getBoundingBox().getCenter(),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)).getType() == HitResult.Type.MISS;
    }

    @Override
    protected void damageTarget(Entity target) {
        if (getOwner() != null && DamageSources.applyDamage(target, damage,
                damageSourceSpell().getDamageSource(this, getOwner())) && target instanceof LivingEntity living) {
            FrostHelper.applyFrost(living, 3);
        }
    }
}
