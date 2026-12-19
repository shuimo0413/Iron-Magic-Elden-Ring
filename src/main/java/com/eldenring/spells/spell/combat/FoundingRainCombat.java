package com.eldenring.spells.spell.combat;

import com.eldenring.spells.entity.FoundingRainDropEntity;
import com.eldenring.spells.entity.FoundingRainOfStarsEntity;
import com.eldenring.spells.particle.foundingrain.FoundingRainFx;
import com.eldenring.spells.registry.ModSpells;
import io.redspace.ironsspellbooks.damage.DamageSources;
import io.redspace.ironsspellbooks.damage.SpellDamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * 创星雨战斗结算。
 * <p>
 * 主路径是 {@link #applyZonePulse}：粒子雨 + 落区脉冲。
 * {@link #explode} 仅留给已停用的雨针实体残留引用，避免编译断裂。
 */
public final class FoundingRainCombat {

    /** 判定「在落区内」时半径额外放宽（方块），擦边也算。 */
    private static final double ZONE_MEMBERSHIP_PADDING_BLOCKS = 0.4;

    private FoundingRainCombat() {
    }

    /**
     * 判断某个实体能不能被这场星雨打：活着、不是旁观者、不是施法者本人、也不是友军。
     *
     * @param caster    施法者，可为 null
     * @param candidate 候选目标，不允许为 null
     * @return 可结算伤害时为 true
     */
    public static boolean canDamage(@Nullable Entity caster, LivingEntity candidate) {
        if (!candidate.isAlive() || candidate.isSpectator() || candidate == caster) {
            return false;
        }
        return caster == null || !DamageSources.isFriendlyFireBetween(caster, candidate);
    }

    /**
     * 对落区圆柱内所有可伤目标结算一次脉冲伤害，并在脚边刷稀疏涟漪。
     *
     * @param rainCloud          时序实体（伤害源与云心），不允许为 null
     * @param groundCenter       落区地面圆心，不允许为 null
     * @param cloudHeightBlocks  云层离地高度；圆柱上沿取云心略上
     * @param zoneRadiusBlocks   落区半径
     * @param damagePerPulse     本次脉冲伤害
     */
    public static void applyZonePulse(
            FoundingRainOfStarsEntity rainCloud,
            Vec3 groundCenter,
            double cloudHeightBlocks,
            double zoneRadiusBlocks,
            float damagePerPulse
    ) {
        Entity caster = rainCloud.getOwner();
        SpellDamageSource damageSource = ModSpells.FOUNDING_RAIN_OF_STARS.get()
                .getDamageSource(rainCloud, caster);

        double searchRadius = zoneRadiusBlocks + ZONE_MEMBERSHIP_PADDING_BLOCKS;
        double searchRadiusSquared = searchRadius * searchRadius;
        AABB searchBox = new AABB(
                groundCenter.x - searchRadius,
                groundCenter.y - 2.0,
                groundCenter.z - searchRadius,
                groundCenter.x + searchRadius,
                groundCenter.y + cloudHeightBlocks + 1.0,
                groundCenter.z + searchRadius
        );

        // 逐个可伤生物结算；水平落在圆盘外则跳过
        for (LivingEntity target : rainCloud.level().getEntitiesOfClass(
                LivingEntity.class,
                searchBox,
                candidate -> canDamage(caster, candidate)
        )) {
            double offsetX = target.getX() - groundCenter.x;
            double offsetZ = target.getZ() - groundCenter.z;
            // 水平落在圆盘外则跳过；竖直夹在地表附近到云层之间由搜索盒大致保证。
            if (offsetX * offsetX + offsetZ * offsetZ > searchRadiusSquared) {
                continue;
            }
            DamageSources.applyDamage(target, damagePerPulse, damageSource);
            FoundingRainFx.spawnSparseGroundRipple(
                    rainCloud.level(),
                    target.getX(),
                    target.getY(),
                    target.getZ()
            );
        }
    }

    /**
     * 旧雨针实体命中结算（施法路径已不再生成该实体）。
     *
     * @param star             雨针实体，不允许为 null
     * @param blastCenter      爆炸中心，不允许为 null
     * @param directHitEntity  直接命中的实体，可为 null
     */
    public static void explode(FoundingRainDropEntity star, Vec3 blastCenter, @Nullable Entity directHitEntity) {
        Entity caster = star.getOwner();
        SpellDamageSource damageSource = ModSpells.FOUNDING_RAIN_OF_STARS.get().getDamageSource(star, caster);
        float damageAmount = star.getDamage();
        if (directHitEntity != null) {
            DamageSources.applyDamage(directHitEntity, damageAmount, damageSource);
        }
        double blastRadiusBlocks = star.blastRadiusBlocks();
        if (blastRadiusBlocks <= 0.0) {
            return;
        }
        double blastRadiusSquared = blastRadiusBlocks * blastRadiusBlocks;
        AABB searchBox = new AABB(blastCenter, blastCenter).inflate(blastRadiusBlocks);
        // 范围内其它目标按到包围盒距离结算，跳过已直接命中的那个
        for (LivingEntity target : star.level().getEntitiesOfClass(
                LivingEntity.class,
                searchBox,
                candidate -> candidate != directHitEntity && canDamage(caster, candidate)
        )) {
            if (distanceToBoxSquared(blastCenter, target.getBoundingBox()) > blastRadiusSquared) {
                continue;
            }
            DamageSources.applyDamage(target, damageAmount, damageSource);
        }
    }

    /**
     * 点到 AABB 的最短距离平方（点在盒内时为 0）。
     */
    private static double distanceToBoxSquared(Vec3 point, AABB box) {
        double deltaX = Math.max(Math.max(box.minX - point.x, 0.0), point.x - box.maxX);
        double deltaY = Math.max(Math.max(box.minY - point.y, 0.0), point.y - box.maxY);
        double deltaZ = Math.max(Math.max(box.minZ - point.z, 0.0), point.z - box.maxZ);
        return deltaX * deltaX + deltaY * deltaY + deltaZ * deltaZ;
    }
}
