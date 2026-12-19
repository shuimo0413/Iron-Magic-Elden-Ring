package com.eldenring.spells.client;

import com.eldenring.spells.EldenRingSpellsMod;
import com.eldenring.spells.registry.ModSpells;
import com.eldenring.spells.spell.curve.AdulasMoonbladeCastCurve;
import com.eldenring.spells.spell.curve.CarianGreatswordCastCurve;
import com.eldenring.spells.spell.curve.CarianPiercerCastCurve;
import com.eldenring.spells.spell.curve.CarianSlicerCastCurve;
import com.mojang.blaze3d.platform.InputConstants;
import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.network.casting.CancelCastPacket;
import io.redspace.ironsspellbooks.player.ClientMagicData;
import io.redspace.ironsspellbooks.player.KeyMappings;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.client.event.MovementInputUpdateEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import io.redspace.ironsspellbooks.setup.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/** 四种悬浮魔剑只接管本地输入、移动与施法条；人物动画由铁魔法管理。 */
@Mod.EventBusSubscriber(modid = EldenRingSpellsMod.MOD_ID, value = Dist.CLIENT)
public final class CarianSwordInput {
    private static final ResourceLocation CAST_BAR_LAYER_ID = IronsSpellbooks.id("cast_bar");
    private static Rhythm activeRhythm;
    private static int elapsedTicks;
    private static boolean cancelSent;
    private static boolean releasePending;
    private static float unslowedForwardImpulse;
    private static float unslowedLeftImpulse;

    private CarianSwordInput() {
    }

    /** 挥动时长与完整周期均为 tick；直接复用命中时间轴，避免连斩逐刀漂移。 */
    private enum Rhythm {
        SLICER(CarianSlicerCastCurve.SLASH_DURATION_TICKS, CarianSlicerCastCurve.SLASH_DURATION_TICKS),
        GREAT(CarianGreatswordCastCurve.SLASH_DURATION_TICKS, CarianGreatswordCastCurve.SLASH_CYCLE_TICKS),
        MOON(AdulasMoonbladeCastCurve.SLASH_DURATION_TICKS, AdulasMoonbladeCastCurve.SLASH_CYCLE_TICKS),
        PIERCE(CarianPiercerCastCurve.SLASH_DURATION_TICKS, CarianPiercerCastCurve.SLASH_DURATION_TICKS);

        final int durationTicks;
        final int cycleTicks;

        Rhythm(int durationTicks, int cycleTicks) {
            this.durationTicks = durationTicks;
            this.cycleTicks = cycleTicks;
        }
    }

    /** 取消包没有法术 ID，切换法术后不能再给上一刀补发取消。 */
    private static Rhythm currentRhythm() {
        if (Minecraft.getInstance().player == null || !ClientMagicData.isCasting()) {
            return null;
        }
        String spellId = ClientMagicData.getCastingSpellId();
        if (ModSpells.CARIAN_SLICER.get().getSpellId().equals(spellId)) return Rhythm.SLICER;
        if (ModSpells.CARIAN_GREATSWORD.get().getSpellId().equals(spellId)) return Rhythm.GREAT;
        if (ModSpells.ADULAS_MOONBLADE.get().getSpellId().equals(spellId)) return Rhythm.MOON;
        if (ModSpells.CARIAN_PIERCER.get().getSpellId().equals(spellId)) return Rhythm.PIERCE;
        return null;
    }

    /** 铁魔法施法减速前保存本地移动输入。 */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void captureMovement(MovementInputUpdateEvent event) {
        if (event.getEntity() != Minecraft.getInstance().player || currentRhythm() == null) return;
        unslowedForwardImpulse = event.getInput().forwardImpulse;
        unslowedLeftImpulse = event.getInput().leftImpulse;
    }

    /** 保留四个剑咒原有的全速移动。 */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void restoreMovement(MovementInputUpdateEvent event) {
        if (event.getEntity() != Minecraft.getInstance().player || currentRhythm() == null) return;
        event.getInput().forwardImpulse = unslowedForwardImpulse;
        event.getInput().leftImpulse = unslowedLeftImpulse;
    }

    /** 连击没有额外蓄力阶段，不显示持续施法条。 */
    @SubscribeEvent
    public static void hideChargeBar(RenderGuiOverlayEvent.Pre event) {
        if (CAST_BAR_LAYER_ID.equals(event.getOverlay().id()) && currentRhythm() != null) event.setCanceled(true);
    }

    /** 松手只完成当前刀，收招空档可立即退出；贯刺无论是否长按都只出一次。 */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        // 1.20.1 的 ClientTickEvent 每 tick 有 PRE / END 两次；等价 NeoForge Post 的是 END。
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Rhythm rhythm = currentRhythm();
        if (rhythm != activeRhythm) {
            activeRhythm = rhythm;
            elapsedTicks = 0;
            releasePending = false;
            cancelSent = false;
        }
        if (rhythm == null || cancelSent) return;
        int cycleTick = elapsedTicks++ % rhythm.cycleTicks;
        releasePending |= rhythm == Rhythm.PIERCE || !isAnyCastHoldKeyPhysicallyDown();
        if (releasePending && cycleTick + 1 >= rhythm.durationTicks) {
            PacketDistributor.sendToServer(new CancelCastPacket(true));
            cancelSent = true;
        }
    }

    private static boolean isAnyCastHoldKeyPhysicallyDown() {
        if (isKeyMappingPhysicallyDown(Minecraft.getInstance().options.keyUse)) {
            return true;
        }
        if (isKeyMappingPhysicallyDown(KeyMappings.SPELLBOOK_CAST_ACTIVE_KEYMAP)) {
            return true;
        }
        for (KeyMapping quickCastMapping : KeyMappings.QUICK_CAST_MAPPINGS) {
            if (isKeyMappingPhysicallyDown(quickCastMapping)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isKeyMappingPhysicallyDown(KeyMapping mapping) {
        if (mapping.isUnbound()) {
            return false;
        }
        return isPhysicalKeyDown(mapping.getKey());
    }

    private static boolean isPhysicalKeyDown(InputConstants.Key key) {
        if (key == null || key.equals(InputConstants.UNKNOWN)) {
            return false;
        }
        long windowHandle = Minecraft.getInstance().getWindow().getWindow();
        if (key.getType() == InputConstants.Type.MOUSE) {
            return GLFW.glfwGetMouseButton(windowHandle, key.getValue()) == GLFW.GLFW_PRESS;
        }
        return InputConstants.isKeyDown(windowHandle, key.getValue());
    }
}
