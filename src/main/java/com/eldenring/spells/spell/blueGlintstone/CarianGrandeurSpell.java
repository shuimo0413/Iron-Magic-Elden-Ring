package com.eldenring.spells.spell.blueGlintstone;

import com.eldenring.spells.EldenRingSpellsMod;
import com.eldenring.spells.client.render.carian.CarianGrandeurAnimation;
import com.eldenring.spells.config.EldenRingServerConfig;
import com.eldenring.spells.registry.ModItems;
import com.eldenring.spells.registry.ModSchools;
import com.eldenring.spells.spell.base.EldenRingAbstractSpell;
import com.eldenring.spells.spell.combat.CarianGrandeurCombat;
import io.redspace.ironsspellbooks.api.config.DefaultConfig;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.spells.*;
import io.redspace.ironsspellbooks.api.util.AnimationHolder;
import io.redspace.ironsspellbooks.api.util.Utils;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.List;
import java.util.Optional;

/** 伟哉卡利亚。蓄力由剑的使用时间决定，松手后交给铁魔法结算一次施法。 */
public final class CarianGrandeurSpell extends EldenRingAbstractSpell {
    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(EldenRingSpellsMod.MOD_ID, "carian_grandeur");
    /** 铁魔法双手下劈第 11 tick 举至最高，第 16 tick 落刃。 */
    public static final int HOLD_TICK = 11, HIT_TICK = 16;
    public static Stats stats = new Stats(EldenRingServerConfig.GRANDEUR_MANA, EldenRingServerConfig.GRANDEUR_STAGE_TICKS,
            EldenRingServerConfig.GRANDEUR_DAMAGE, EldenRingServerConfig.GRANDEUR_REACH,
            EldenRingServerConfig.GRANDEUR_HALF_WIDTH, EldenRingServerConfig.GRANDEUR_GROWTH);

    /** 客户端魔剑和服务端命中共用距离、半宽（格）与蓄力阈值（tick）。 */
    public record Stats(int mana, int stageTicks, int damage, double reach, double halfWidth, double growth) {
        public int stage(int ticks) { return Math.min(2, Math.max(0, ticks) / stageTicks); }
        public double scale(int stage) { return 1 + stage * growth; }
    }

    /** 只存在于本次施法，按实际剑栈检查中途换手。 */
    public record Strike(ItemStack sword, int heldTicks) implements ICastData {
        @Override public void reset() {}
    }

    private final DefaultConfig config = new DefaultConfig().setSchoolResource(ModSchools.GLINTSTONE_RESOURCE)
            .setMinRarity(SpellRarity.EPIC).setMaxLevel(1).setCooldownSeconds(4).setAllowCrafting(false).build();

    public CarianGrandeurSpell() {
        applyBookStats(stats.mana(), 0, stats.damage(), 0, HIT_TICK);
    }

    @Override public ResourceLocation getSpellResource() { return ID; }
    @Override public DefaultConfig getDefaultConfig() { return config; }
    @Override public CastType getCastType() { return CastType.LONG; }
    @Override public boolean allowLooting() { return false; }
    @Override public boolean allowCrafting() { return false; }
    @Override public boolean canBeCraftedBy(Player player) { return false; }
    @Override public Optional<SoundEvent> getCastStartSound() { return Optional.empty(); }
    @Override public Optional<SoundEvent> getCastFinishSound() { return Optional.empty(); }
    @Override public AnimationHolder getCastStartAnimation() { return AnimationHolder.pass(); }
    @Override public AnimationHolder getCastFinishAnimation() { return AnimationHolder.pass(); }

    @Override
    public List<MutableComponent> getUniqueInfo(int level, LivingEntity caster) {
        double power = getSpellPower(level, caster);
        return List.of(info("damage", power), info("reach", stats.reach()));
    }

    private static MutableComponent info(String key, double base) {
        return Component.translatable("ui.iss_elden_ring.grandeur_" + key, Utils.stringTruncation(base, 1),
                Utils.stringTruncation(base * stats.scale(1), 1), Utils.stringTruncation(base * stats.scale(2), 1));
    }

    /** 点按仍播完上举，蓄满后松手只需剩余的下劈时间，不重复起手。 */
    @Override
    public int getEffectiveCastTime(int level, LivingEntity caster) {
        if (caster instanceof Player player && !player.level().isClientSide
                && MagicData.getPlayerMagicData(player).getAdditionalCastData() instanceof Strike strike) {
            return HIT_TICK - Math.min(HOLD_TICK, strike.heldTicks());
        }
        return HIT_TICK;
    }

    @Override
    public boolean checkPreCastConditions(Level level, int tier, LivingEntity caster, MagicData data) {
        return caster.isAlive() && !caster.isSpectator() && caster.getMainHandItem().is(ModItems.CARIAN_KNIGHTS_SWORD.get())
                && data.getAdditionalCastData() instanceof Strike strike && strike.sword() == caster.getMainHandItem();
    }

    @Override
    public void onClientPreCast(Level level, int tier, LivingEntity caster, InteractionHand hand, MagicData data) {
        CarianGrandeurAnimation.release(caster);
    }

    /** 抬手途中换剑立即取消，避免空挥仍触发耗蓝和冷却。 */
    @Override
    public void onServerCastTick(Level level, int tier, LivingEntity caster, MagicData data) {
        if (caster instanceof ServerPlayer player && !checkPreCastConditions(level, tier, caster, data)) {
            Utils.serverSideCancelCast(player, false);
        }
    }

    /** 结算 tick 内也可能发生换手，须在铁魔法扣蓝前再检查一次。 */
    @Override
    public void castSpell(Level level, int tier, ServerPlayer player, CastSource source, boolean cooldown) {
        if (source == CastSource.SWORD && checkPreCastConditions(level, tier, player, MagicData.getPlayerMagicData(player))) {
            super.castSpell(level, tier, player, source, cooldown);
        }
    }

    @Override
    public void onCast(Level level, int tier, LivingEntity caster, CastSource source, MagicData data) {
        if (!(level instanceof ServerLevel server) || source != CastSource.SWORD
                || !checkPreCastConditions(level, tier, caster, data)) return;
        Strike strike = (Strike) data.getAdditionalCastData();
        int stage = stats.stage(strike.heldTicks());
        CarianGrandeurCombat.slam(server, caster, stage, getSpellPower(tier, caster));
        super.onCast(level, tier, caster, source, data);
    }
}
