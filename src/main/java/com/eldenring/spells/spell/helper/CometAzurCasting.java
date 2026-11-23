package com.eldenring.spells.spell.helper;

import com.eldenring.spells.entity.CometAzurJetEntity;
import com.eldenring.spells.particle.cometazur.CometAzurFx;
import com.eldenring.spells.spell.originGlintstone.CometAzurSpell;
import com.eldenring.spells.spell.data.CometAzurCastData;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

/**
 * 彗星亚兹勒施法期辅助：更新实时施法状态并补刷喷流实体。
 * <p>
 * {@code CometAzurSpell} 只保留铁魔法生命周期回调；这些细节不进 Spell 本体。
 * <p>
 * 万法皆通女仆管线每约 10 tick 会把 {@code MagicData.additionalCastData}
 * 盖成 {@code TargetEntityCastData}（星之酒狐走 ASCM 不会）。喷流实体超过 1 tick
 * 没被 {@link CometAzurJetEntity#refreshWhileCasting} 就会自毁，所以必须在
 * {@code onServerCastTick} / {@code onCast} 里像铁魔法 Fire Breath 一样重绑本咒 CastData。
 */
public final class CometAzurCasting {

    /** 找回仍存活喷流时的搜箱半边长（方块）。 */
    private static final double OWNED_JET_SEARCH_HALF_EXTENT_BLOCKS = 8.0;

    private CometAzurCasting() {
    }

    /**
     * 若 CastData 已被盖掉则重建，并尽量找回仍存活的喷流、避免重放蓄力冲击波。
     *
     * @param elapsedCastTicks 本段吟唱已过 tick（duration - remaining）
     */
    public static CometAzurCastData ensureCastData(
            Level level,
            LivingEntity caster,
            MagicData playerMagicData,
            int elapsedCastTicks
    ) {
        if (playerMagicData.getAdditionalCastData() instanceof CometAzurCastData existingCastData) {
            return existingCastData;
        }

        CometAzurCastData castData = new CometAzurCastData(
                CometAzurFx.vortexCenterInFrontOf(caster),
                CometAzurFx.jetMouthInFrontOf(caster),
                caster.getYRot(),
                caster.getXRot()
        );
        CometAzurJetEntity existingJet = findOwnedJet(level, caster);
        if (existingJet != null) {
            castData.bindJetEntity(existingJet);
            castData.forceMarkChargeShockwaveSpawned();
        } else if (elapsedCastTicks >= CometAzurSpell.STARTUP_DURATION_TICKS) {
            // 已过蓄力窗：喷流可能刚被饿死，补刷时不要再放冲击波 / 射出音。
            castData.forceMarkChargeShockwaveSpawned();
        }
        playerMagicData.setAdditionalCastData(castData);
        return castData;
    }

    /**
     * 按施法者找回尚未 discard 的亚兹勒喷流（CastData 被盖掉后引用会丢）。
     */
    public static CometAzurJetEntity findOwnedJet(Level level, LivingEntity caster) {
        AABB searchBox = caster.getBoundingBox().inflate(OWNED_JET_SEARCH_HALF_EXTENT_BLOCKS);
        for (CometAzurJetEntity jetEntity : level.getEntitiesOfClass(
                CometAzurJetEntity.class,
                searchBox,
                candidate -> !candidate.isRemoved()
        )) {
            if (jetEntity.getOwner() == caster) {
                return jetEntity;
            }
        }
        return null;
    }

    /** 每个施法 tick 按施法者当前位置和视线刷新喷流锚点。 */
    public static void updateCastState(LivingEntity entity, CometAzurCastData castData) {
        castData.updateAim(
                CometAzurFx.vortexCenterInFrontOf(entity),
                CometAzurFx.jetMouthInFrontOf(entity),
                entity.getYRot(),
                entity.getXRot()
        );
    }

    /**
     * 喷流实体丢了就补刷；还在就刷新伤害，避免蓄力结束后空窗。
     */
    public static void ensureJetEntity(
            Level level,
            LivingEntity caster,
            CometAzurCastData castData,
            float damagePerHit,
            int spellLevel
    ) {
        CometAzurJetEntity existingJet = castData.jetEntity();
        if (existingJet == null || existingJet.isRemoved()) {
            CometAzurJetEntity jetEntity = new CometAzurJetEntity(
                    level,
                    caster,
                    castData,
                    damagePerHit,
                    spellLevel
            );
            level.addFreshEntity(jetEntity);
            castData.bindJetEntity(jetEntity);
            return;
        }
        existingJet.refreshWhileCasting(castData, damagePerHit, spellLevel);
    }

    /**
     * 松手 / 没蓝 / 时间到：立刻拆掉喷流。铁魔法随后 {@code reset()} 再拆一次也安全。
     */
    public static void discardJet(CometAzurCastData castData) {
        if (castData == null) {
            return;
        }
        discardJet(castData.jetEntity());
        castData.bindJetEntity(null);
    }

    /** 按实体引用拆喷流；CastData 已丢失时用 {@link #findOwnedJet} 的结果。 */
    public static void discardJet(@Nullable CometAzurJetEntity jetEntity) {
        if (jetEntity != null && !jetEntity.isRemoved()) {
            jetEntity.discard();
        }
    }
}
