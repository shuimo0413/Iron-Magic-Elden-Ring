package com.eldenring.spells.entity;

import com.eldenring.spells.registry.ModEntities;
import com.eldenring.spells.registry.ModSpells;
import com.eldenring.spells.spell.combat.CarianSlicerCombat;
import com.eldenring.spells.spell.curve.CarianSlicerCastCurve;
import com.eldenring.spells.spell.fx.CarianSlicerFx;
import com.eldenring.spells.spell.helper.FloatingSwordCastGuard;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.entity.mobs.AntiMagicSusceptible;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;

/** 卡利亚迅剑：服务端按时间轴结算，客户端以同一实体为悬浮剑渲染原点。 */
public class CarianSlicerEntity extends Projectile implements AntiMagicSusceptible {

    /**
     * 服务端实体年龄（tick）。客户端用它驱动剑姿，和命中帧、斩击音共用同一把尺子。
     * 不用世界时间相减：客户端与服务端的游戏刻不必相同，相减会让画面漂离音效。
     */
    private static final EntityDataAccessor<Integer> BLADE_AGE_TICKS =
            SynchedEntityData.defineId(CarianSlicerEntity.class, EntityDataSerializers.INT);

    private float slashDamage;
    private boolean stopRequested;
    private int stopRequestedAtAge = -1;

    public CarianSlicerEntity(EntityType<? extends CarianSlicerEntity> entityType, Level level) {
        super(entityType, level);
        this.noPhysics = true;
        this.setNoGravity(true);
    }

    public CarianSlicerEntity(Level level, LivingEntity caster, float slashDamage) {
        this(ModEntities.CARIAN_SLICER.get(), level);
        setOwner(caster);
        entityData.set(BLADE_AGE_TICKS, 0);
        this.slashDamage = slashDamage;
        snapToOwner(caster);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(BLADE_AGE_TICKS, 0);
    }

    /** 视觉年龄（tick）。客户端跟随服务端同步值，服务端仍以自身计时结算。 */
    public int bladeAgeTicks() {
        return entityData.get(BLADE_AGE_TICKS);
    }

    /**
     * 吟唱结束：本刀命中窗跑完后再消失，避免 CancelCast 吃掉最后一刀伤害。
     */
    public void requestStop() {
        if (this.stopRequested) {
            return;
        }
        this.stopRequested = true;
        this.stopRequestedAtAge = this.tickCount;
    }

    public void setSlashDamage(float slashDamage) {
        this.slashDamage = slashDamage;
    }

    @Override
    public void tick() {
        super.tick();
        LivingEntity livingOwner = getOwner() instanceof LivingEntity living ? living : null;
        if (livingOwner == null || !livingOwner.isAlive()) {
            // 网络追踪时施法者可能晚一帧到达。
            if (!level().isClientSide) {
                discard();
            }
            return;
        }
        snapToOwner(livingOwner);
        if (!level().isClientSide) {
            entityData.set(BLADE_AGE_TICKS, this.tickCount);
        }

        if (!level().isClientSide) {
            if (CarianSlicerCastCurve.hasFinishedSlashBudget(this.tickCount)
                    || FloatingSwordCastGuard.playerCastHasEnded(
                            livingOwner,
                            ModSpells.CARIAN_SLICER.get().getSpellId(),
                            this.tickCount)) {
                requestStop();
            }
            if (CarianSlicerCastCurve.isHitTick(this.tickCount)
                    && CarianSlicerCastCurve.slashSequenceIndex(this.tickCount)
                    < CarianSlicerCastCurve.MAXIMUM_SLASH_COUNT) {
                CarianSlicerCombat.resolveSlash(this, level(), this.slashDamage);
                CarianSlicerFx.playSlashSound(level(), livingOwner);
            }
        }

        if (this.stopRequested) {
            int ticksSinceStop = this.tickCount - this.stopRequestedAtAge;
            boolean hitWindowAlreadyPassed =
                    CarianSlicerCastCurve.tickIntoCurrentSlash(this.tickCount)
                            > CarianSlicerCastCurve.HIT_TICK;
            if (hitWindowAlreadyPassed || ticksSinceStop >= CarianSlicerCastCurve.STOP_GRACE_TICKS) {
                discard();
            }
        }
    }

    private void snapToOwner(LivingEntity owner) {
        setPos(owner.getX(), owner.getY() + owner.getBbHeight() * 0.5, owner.getZ());
        setYRot(owner.getYRot());
        this.yRotO = getYRot();
    }

    @Override
    public void onAntiMagic(MagicData playerMagicData) {
        discard();
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag compoundTag) {
        super.addAdditionalSaveData(compoundTag);
        compoundTag.putFloat("SlashDamage", this.slashDamage);
        compoundTag.putBoolean("StopRequested", this.stopRequested);
        compoundTag.putInt("StopRequestedAtAge", this.stopRequestedAtAge);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag compoundTag) {
        super.readAdditionalSaveData(compoundTag);
        this.slashDamage = compoundTag.getFloat("SlashDamage");
        this.stopRequested = compoundTag.getBoolean("StopRequested");
        this.stopRequestedAtAge = compoundTag.getInt("StopRequestedAtAge");
    }

    @Override
    public boolean isPickable() {
        return false;
    }
}
