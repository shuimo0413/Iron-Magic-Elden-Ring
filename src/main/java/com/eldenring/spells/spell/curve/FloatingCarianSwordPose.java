package com.eldenring.spells.spell.curve;


import net.minecraft.util.Mth;
/**
 * 施法者局部坐标中的剑柄位置（方块）、刃轴角度（度）和凝结比例，不依赖模型骨骼。
 * <p>
 * 迅剑 / 大剑 / 月光剑不在关键帧之间直线插值，而是「支点 + 斩击平面 + 平面内转角」：
 * 剑柄绕支点走小圆、刃尖走大圆，光轨扫面天然是圆滑月牙；刃面贴着斩击平面，刃口领先。
 * 每刀节奏统一为：蓄势回拉 → 爆发加速（速度峰值落在命中帧附近）→ 越过目标的余势 → 回位到下一刀起势。
 * <ul>
 *   <li>迅剑：右上→左下袈裟斩、左上→右下逆袈裟，收刀时手腕翻转接下一刀，整串连斩画出「∞」字。</li>
 *   <li>大剑：偶数刀从右肩后方举剑斜劈砸地，奇数刀贴腰从左后方回身横扫到右后方。</li>
 *   <li>月光剑：刃尖走「两端高、中间低」的新月弧，左右往返；命中帧剑尖正对前方，与剑气对齐。</li>
 * </ul>
 */
public record FloatingCarianSwordPose(float right, float up, float forward, float yaw, float pitch,
                                     float roll, float scale, boolean trailing) {
    /** 贯刺爆发段（tick）；越短则越接近瞬间出剑。 */
    private static final float THRUST_DURATION_TICKS = 3f;
    /** 贯刺剑柄最远前移（方块）；调大使整把剑离施法者更远。 */
    private static final float THRUST_REACH_BLOCKS = 3.9f;

    // ---------------------------------------------------------------- 迅剑

    /** 迅剑斩击平面倾角（度）。0 = 水平横斩、90 = 竖劈；调大 → 更像从头顶往下切。 */
    private static final float SLICER_PLANE_TILT_DEGREES = 34f;
    /** 迅剑斩击平面前倾（度）：正前方的刃向下压，砍向对手躯干而不是头顶。 */
    private static final float SLICER_PLANE_LEAN_DEGREES = 6f;
    /** 迅剑起势 / 收刀相对正前方的平面内转角（度）。调大 → 起手更靠肩后、收刀更深，弧更长。 */
    private static final float SLICER_SWEEP_LIMIT_DEGREES = 108f;
    /** 迅剑出刀前再往后拉的角度（度）。调大 → 蓄势更明显，但出刀前的停顿也更显眼。 */
    private static final float SLICER_WINDUP_PULLBACK_DEGREES = 16f;
    /** 迅剑支点（相当于握剑手腕）相对腰部的位置（方块）。 */
    private static final float SLICER_PIVOT_RIGHT_BLOCKS = 0.10f;
    private static final float SLICER_PIVOT_UP_BLOCKS = 0.24f;
    private static final float SLICER_PIVOT_FORWARD_BLOCKS = 0.26f;
    /** 迅剑剑柄离支点的半径（方块）。调大 → 整个弧更外扩。 */
    private static final float SLICER_HILT_RADIUS_BLOCKS = 0.5f;
    /** 迅剑出刀时支点前冲距离（方块），模拟踏步送肩。调大 → 突进感更强。 */
    private static final float SLICER_LUNGE_BLOCKS = 0.32f;
    /** 迅剑蓄势结束、开始爆发的 tick。 */
    private static final float SLICER_WINDUP_END_TICK = 1.2f;
    /** 迅剑斩击到位的 tick。与蓄势结束的中点就是速度峰值，落在命中帧附近。 */
    private static final float SLICER_STRIKE_END_TICK = 6.8f;
    /** 迅剑开始翻腕回位的 tick；之后到本刀结束都在转到下一刀的起势。 */
    private static final float SLICER_RECOVERY_START_TICK = 7.2f;
    /** 迅剑爆发锐度：中段峰速是平均速度的倍数（≥3）。调大 → 起刀更慢、中段更快更脆。 */
    private static final float SLICER_STRIKE_SHARPNESS = 3.3f;
    /** 迅剑首刀从无到有的凝结时长（tick）。 */
    private static final float SLICER_MATERIALIZE_TICKS = 1.4f;
    /** 迅剑记录光轨的时间窗（tick）。 */
    private static final float SLICER_TRAIL_START_TICK = 1.0f;
    private static final float SLICER_TRAIL_END_TICK = 7.6f;

    // ---------------------------------------------------------------- 大剑

    /**
     * 大剑重劈起势：支点在右肩前上方，斩击平面右侧抬高 60°，剑举在右肩后上方。
     * 字段依次为支点右 / 上 / 前（方块）、平面倾角、平面前倾、平面内转角（度）。
     */
    private static final SwingFrame GREATSWORD_CLEAVE_STANCE = new SwingFrame(0.30f, 0.46f, 0.20f, 60f, 0f, 156f);
    /** 大剑重劈落点的平面内转角（度）。负值 = 刃落向左前下方；调小 → 砸得更深，刃尖更容易插进地面。 */
    private static final float GREATSWORD_CLEAVE_END_SWEEP_DEGREES = -21f;
    /** 大剑横扫起势：支点贴腰，平面左高右低 10°，剑横在左后方。字段同上。 */
    private static final SwingFrame GREATSWORD_SWEEP_STANCE = new SwingFrame(0.02f, 0.02f, 0.30f, -10f, 4f, -118f);
    /** 大剑横扫收势的平面内转角（度）。调大 → 扫得更靠右后方。 */
    private static final float GREATSWORD_SWEEP_END_SWEEP_DEGREES = 104f;
    /** 重劈 / 横扫出刀前的最后回拉（度）。主要蓄势已经在收招空档里的举剑停顿完成。 */
    private static final float GREATSWORD_CLEAVE_PULLBACK_DEGREES = 8f;
    private static final float GREATSWORD_SWEEP_PULLBACK_DEGREES = 8f;
    /** 到位后余势继续滑出的角度（度）。横扫更大，表现大剑的惯性。 */
    private static final float GREATSWORD_CLEAVE_DRIFT_DEGREES = 4f;
    private static final float GREATSWORD_SWEEP_DRIFT_DEGREES = 7f;
    /** 出刀时支点前冲（方块）。重劈更大，像整个人压上去。 */
    private static final float GREATSWORD_CLEAVE_LUNGE_BLOCKS = 0.40f;
    private static final float GREATSWORD_SWEEP_LUNGE_BLOCKS = 0.30f;
    /** 重劈蓄势结束 / 劈到位的 tick。重劈弧的中点在头顶前上方，窗口前移让命中帧时刃正好落到胸前。 */
    private static final float GREATSWORD_CLEAVE_WINDUP_END_TICK = 0.9f;
    private static final float GREATSWORD_CLEAVE_STRIKE_END_TICK = 5.6f;
    /** 横扫蓄势结束 / 扫到位的 tick。中点即正前方，对齐命中帧。 */
    private static final float GREATSWORD_SWEEP_WINDUP_END_TICK = 1.5f;
    private static final float GREATSWORD_SWEEP_STRIKE_END_TICK = 6.5f;
    /** 爆发锐度（≥3），含义同迅剑。重劈略钝，落地更沉。 */
    private static final float GREATSWORD_CLEAVE_SHARPNESS = 3.3f;
    private static final float GREATSWORD_SWEEP_SHARPNESS = 3.2f;
    /** 大剑剑柄离支点的半径（方块）。 */
    private static final float GREATSWORD_HILT_RADIUS_BLOCKS = 0.5f;
    /** 收招空档里移到下一刀起势所用的 tick（从空档开始算）；剩下的时间举剑停顿蓄势。 */
    private static final float GREATSWORD_REPOSITION_TICKS = 6f;
    /** 回位时倾角在前百分之多少的进度里转完：先把剑抬平，避免拖着刃尖穿过地面。 */
    private static final float GREATSWORD_REPOSITION_TILT_SHARE = 0.6f;
    /** 收招空档里的悬浮起伏（方块）。 */
    private static final float GREATSWORD_HOVER_BOB_BLOCKS = 0.05f;
    /** 大剑首刀凝结时长（tick）。 */
    private static final float GREATSWORD_MATERIALIZE_TICKS = 1.8f;
    /** 大剑记录光轨的时间窗（tick）。 */
    private static final float GREATSWORD_TRAIL_START_TICK = 0.8f;
    private static final float GREATSWORD_TRAIL_END_TICK = 7.4f;

    // ---------------------------------------------------------------- 月光剑

    /** 月光剑支点相对腰部的位置（方块）。压低支点，第一人称也能看到整片新月扫面。 */
    private static final float MOONBLADE_PIVOT_RIGHT_BLOCKS = 0f;
    private static final float MOONBLADE_PIVOT_UP_BLOCKS = 0.08f;
    private static final float MOONBLADE_PIVOT_FORWARD_BLOCKS = 0.32f;
    /** 月光剑平面前倾（度）：正前方的刃压低，形成新月的「月底」。 */
    private static final float MOONBLADE_PLANE_LEAN_DEGREES = 10f;
    /** 月牙两角抬起的倾角（度）：刃转到正侧方时平面倾这么多。调大 → 月牙更弯、两角更高。 */
    private static final float MOONBLADE_HORN_LIFT_DEGREES = 24f;
    /** 月光剑起势 / 收势的平面内转角（度）。 */
    private static final float MOONBLADE_START_SWEEP_DEGREES = 112f;
    private static final float MOONBLADE_END_SWEEP_DEGREES = 108f;
    /** 出刀前回拉（度）与到位后余势（度）。 */
    private static final float MOONBLADE_WINDUP_PULLBACK_DEGREES = 14f;
    private static final float MOONBLADE_DRIFT_DEGREES = 6f;
    /** 出刀时支点前冲（方块）。 */
    private static final float MOONBLADE_LUNGE_BLOCKS = 0.30f;
    /** 蓄势结束 / 斩击到位的 tick。中点对齐命中帧，剑气飞出时剑尖正对前方。 */
    private static final float MOONBLADE_WINDUP_END_TICK = 1.4f;
    private static final float MOONBLADE_STRIKE_END_TICK = 6.6f;
    /** 爆发锐度（≥3），含义同迅剑。 */
    private static final float MOONBLADE_STRIKE_SHARPNESS = 3.3f;
    /** 月光剑剑柄离支点的半径（方块）。 */
    private static final float MOONBLADE_HILT_RADIUS_BLOCKS = 0.5f;
    /** 收招空档里把剑再举高的倾角（度），像托起一弯月；空档首尾归零，与下一刀无缝衔接。 */
    private static final float MOONBLADE_REST_RAISE_DEGREES = 14f;
    /** 收招空档里的悬浮起伏（方块）。 */
    private static final float MOONBLADE_HOVER_BOB_BLOCKS = 0.06f;
    /** 月光剑首刀凝结时长（tick）。 */
    private static final float MOONBLADE_MATERIALIZE_TICKS = 2f;
    /** 月光剑记录光轨的时间窗（tick）。 */
    private static final float MOONBLADE_TRAIL_START_TICK = 1.2f;
    private static final float MOONBLADE_TRAIL_END_TICK = 7.6f;

    // ---------------------------------------------------------------- 迅剑

    /**
     * 迅剑：偶数刀右上→左下，奇数刀左上→右下。
     * 每刀收尾把斩击平面翻到另一侧对角（手腕翻转），刚好落在下一刀的起势，连斩不断。
     */
    public static FloatingCarianSwordPose slicer(float tick, int sequence) {
        float direction = (sequence & 1) == 0 ? 1f : -1f;
        float scale = sequence == 0 ? smooth(tick / SLICER_MATERIALIZE_TICKS) : 1f;
        SwingFrame stance = slicerStance(direction);
        float endSweep = -SLICER_SWEEP_LIMIT_DEGREES * direction;
        SwingFrame frame;
        if (tick < SLICER_RECOVERY_START_TICK) {
            frame = swing(stance, endSweep, SLICER_WINDUP_PULLBACK_DEGREES, 0f, SLICER_LUNGE_BLOCKS,
                    SLICER_STRIKE_SHARPNESS, tick, SLICER_WINDUP_END_TICK, SLICER_STRIKE_END_TICK,
                    SLICER_RECOVERY_START_TICK);
        } else {
            float progress = (tick - SLICER_RECOVERY_START_TICK)
                    / (CarianSlicerCastCurve.SLASH_DURATION_TICKS - SLICER_RECOVERY_START_TICK);
            frame = reposition(stance.withSweep(endSweep), slicerStance(-direction), progress, 1f);
        }
        boolean trailing = tick >= SLICER_TRAIL_START_TICK && tick < SLICER_TRAIL_END_TICK;
        return arcPose(frame, SLICER_HILT_RADIUS_BLOCKS, scale, trailing);
    }

    private static SwingFrame slicerStance(float direction) {
        return new SwingFrame(SLICER_PIVOT_RIGHT_BLOCKS, SLICER_PIVOT_UP_BLOCKS, SLICER_PIVOT_FORWARD_BLOCKS,
                SLICER_PLANE_TILT_DEGREES * direction, SLICER_PLANE_LEAN_DEGREES,
                SLICER_SWEEP_LIMIT_DEGREES * direction);
    }

    // ---------------------------------------------------------------- 大剑

    /**
     * 大剑：偶数刀举剑斜劈砸地，奇数刀回身横扫。
     * 收招空档先把剑带到下一刀的起势（重劈后沿左侧抬平拉到左后方；横扫后扛回右肩），再悬停蓄势。
     */
    public static FloatingCarianSwordPose greatsword(float tick, int sequence) {
        float scale = sequence == 0 ? smooth(tick / GREATSWORD_MATERIALIZE_TICKS) : 1f;
        boolean cleave = (sequence & 1) == 0;
        float slashTicks = CarianGreatswordCastCurve.SLASH_DURATION_TICKS;
        SwingFrame frame;
        if (tick < slashTicks) {
            frame = cleave
                    ? swing(GREATSWORD_CLEAVE_STANCE, GREATSWORD_CLEAVE_END_SWEEP_DEGREES,
                            GREATSWORD_CLEAVE_PULLBACK_DEGREES, GREATSWORD_CLEAVE_DRIFT_DEGREES,
                            GREATSWORD_CLEAVE_LUNGE_BLOCKS, GREATSWORD_CLEAVE_SHARPNESS, tick,
                            GREATSWORD_CLEAVE_WINDUP_END_TICK, GREATSWORD_CLEAVE_STRIKE_END_TICK, slashTicks)
                    : swing(GREATSWORD_SWEEP_STANCE, GREATSWORD_SWEEP_END_SWEEP_DEGREES,
                            GREATSWORD_SWEEP_PULLBACK_DEGREES, GREATSWORD_SWEEP_DRIFT_DEGREES,
                            GREATSWORD_SWEEP_LUNGE_BLOCKS, GREATSWORD_SWEEP_SHARPNESS, tick,
                            GREATSWORD_SWEEP_WINDUP_END_TICK, GREATSWORD_SWEEP_STRIKE_END_TICK, slashTicks);
        } else {
            SwingFrame settled = cleave
                    ? settledFrame(GREATSWORD_CLEAVE_STANCE, GREATSWORD_CLEAVE_END_SWEEP_DEGREES,
                            GREATSWORD_CLEAVE_DRIFT_DEGREES)
                    : settledFrame(GREATSWORD_SWEEP_STANCE, GREATSWORD_SWEEP_END_SWEEP_DEGREES,
                            GREATSWORD_SWEEP_DRIFT_DEGREES);
            SwingFrame nextStance = cleave ? GREATSWORD_SWEEP_STANCE : GREATSWORD_CLEAVE_STANCE;
            float ticksIntoRecovery = tick - slashTicks;
            frame = reposition(settled, nextStance, ticksIntoRecovery / GREATSWORD_REPOSITION_TICKS,
                    GREATSWORD_REPOSITION_TILT_SHARE);
            float recoveryProgress = ticksIntoRecovery / CarianGreatswordCastCurve.SLASH_RECOVERY_TICKS;
            frame = frame.raisedBy(GREATSWORD_HOVER_BOB_BLOCKS * (float) Math.sin(Math.PI * recoveryProgress));
        }
        boolean trailing = tick >= GREATSWORD_TRAIL_START_TICK && tick < GREATSWORD_TRAIL_END_TICK;
        return arcPose(frame, GREATSWORD_HILT_RADIUS_BLOCKS, scale, trailing);
    }

    // ---------------------------------------------------------------- 月光剑

    /**
     * 月光剑：偶数刀右→左，奇数刀左→右，刃尖走两端高、中间低的新月弧。
     * 收势停在月牙一角，空档里把剑再托高一点后落回原位，作为下一刀反向的起势。
     */
    public static FloatingCarianSwordPose moonblade(float tick, int sequence) {
        float direction = (sequence & 1) == 0 ? 1f : -1f;
        float scale = sequence == 0 ? smooth(tick / MOONBLADE_MATERIALIZE_TICKS) : 1f;
        float slashTicks = AdulasMoonbladeCastCurve.SLASH_DURATION_TICKS;
        SwingFrame stance = new SwingFrame(MOONBLADE_PIVOT_RIGHT_BLOCKS, MOONBLADE_PIVOT_UP_BLOCKS,
                MOONBLADE_PIVOT_FORWARD_BLOCKS, 0f, MOONBLADE_PLANE_LEAN_DEGREES,
                MOONBLADE_START_SWEEP_DEGREES * direction);
        float endSweep = -MOONBLADE_END_SWEEP_DEGREES * direction;
        SwingFrame frame;
        if (tick < slashTicks) {
            frame = swing(stance, endSweep, MOONBLADE_WINDUP_PULLBACK_DEGREES, MOONBLADE_DRIFT_DEGREES,
                    MOONBLADE_LUNGE_BLOCKS, MOONBLADE_STRIKE_SHARPNESS, tick, MOONBLADE_WINDUP_END_TICK,
                    MOONBLADE_STRIKE_END_TICK, slashTicks);
            frame = frame.withTilt(moonHornTilt(frame.sweepDegrees()));
        } else {
            SwingFrame settled = settledFrame(stance, endSweep, MOONBLADE_DRIFT_DEGREES);
            SwingFrame nextStance = stance.withSweep(-MOONBLADE_START_SWEEP_DEGREES * direction);
            float recoveryProgress = (tick - slashTicks) / AdulasMoonbladeCastCurve.SLASH_RECOVERY_TICKS;
            frame = reposition(settled, nextStance, recoveryProgress, 1f);
            float restEnvelope = (float) Math.sin(Math.PI * Mth.clamp(recoveryProgress, 0f, 1f));
            float hornSide = Math.signum((float) Math.sin(Math.toRadians(frame.sweepDegrees())));
            frame = frame.withTilt(moonHornTilt(frame.sweepDegrees())
                            + MOONBLADE_REST_RAISE_DEGREES * hornSide * restEnvelope)
                    .raisedBy(MOONBLADE_HOVER_BOB_BLOCKS * restEnvelope);
        }
        boolean trailing = tick >= MOONBLADE_TRAIL_START_TICK && tick < MOONBLADE_TRAIL_END_TICK;
        return arcPose(frame, MOONBLADE_HILT_RADIUS_BLOCKS, scale, trailing);
    }

    /** 刃越转向侧面，平面越往那一侧抬：正前方是月底，两侧是月角。 */
    private static float moonHornTilt(float sweepDegrees) {
        return MOONBLADE_HORN_LIFT_DEGREES * (float) Math.sin(Math.toRadians(sweepDegrees));
    }

    // ---------------------------------------------------------------- 贯刺

    /** 右侧斜悬凝结、后引、旋转入线、突进；命中后在远端缩散，避免回程像第二刺。 */
    public static FloatingCarianSwordPose pierce(float tick) {
        float impact = CarianPiercerCastCurve.HIT_TICK;
        float release = impact - THRUST_DURATION_TICKS;
        float windup = smooth(tick / release);
        float thrust = smooth((tick - release) / THRUST_DURATION_TICKS);
        float vanish = smooth((tick - impact - 1f) / (CarianPiercerCastCurve.SLASH_DURATION_TICKS - impact - 1f));
        float forward = 1.42f - windup * 0.58f;
        return new FloatingCarianSwordPose(0.92f * (1f - thrust), 0.35f + 0.32f * windup,
                forward + (THRUST_REACH_BLOCKS - forward) * thrust, -12f * (1f - thrust),
                26f * (1f - windup), 65f - 110f * thrust, smooth(tick / 4f) * (1f - vanish),
                tick >= release - 1f && tick <= impact + 1f);
    }

    // ---------------------------------------------------------------- 斩击时间轴

    /**
     * 一刀的平面内转角与支点前冲：
     * 0 → windupEnd 从起势再回拉；windupEnd → strikeEnd 爆发斩到落点；strikeEnd → settleEnd 余势滑出并收回前冲。
     *
     * @param endSweepDegrees 斩到位的平面内转角；与起势的差决定挥向
     * @param settleEndTick   余势结束 tick；之后由回位接管
     */
    private static SwingFrame swing(SwingFrame stance, float endSweepDegrees, float pullbackDegrees,
                                    float driftDegrees, float lungeBlocks, float sharpness, float tick,
                                    float windupEndTick, float strikeEndTick, float settleEndTick) {
        float swingSign = Math.signum(endSweepDegrees - stance.sweepDegrees());
        float woundSweep = stance.sweepDegrees() - swingSign * pullbackDegrees;
        float strikeProgress = (tick - windupEndTick) / (strikeEndTick - windupEndTick);
        float settleProgress = smooth((tick - strikeEndTick) / (settleEndTick - strikeEndTick));
        float sweep;
        if (tick < windupEndTick) {
            sweep = lerp(stance.sweepDegrees(), woundSweep, smooth(tick / windupEndTick));
        } else if (tick < strikeEndTick) {
            sweep = lerp(woundSweep, endSweepDegrees, strikeCurve(strikeProgress, sharpness));
        } else {
            sweep = endSweepDegrees + swingSign * driftDegrees * settleProgress;
        }
        float lunge = lungeBlocks * smooth(strikeProgress) * (1f - settleProgress);
        return new SwingFrame(stance.pivotRight(), stance.pivotUp(), stance.pivotForward() + lunge,
                stance.tiltDegrees(), stance.leanDegrees(), sweep);
    }

    /** 余势跑完后的落点，供收招空档作为回位起点；必须与 {@link #swing} 在 settleEnd 的结果一致。 */
    private static SwingFrame settledFrame(SwingFrame stance, float endSweepDegrees, float driftDegrees) {
        float swingSign = Math.signum(endSweepDegrees - stance.sweepDegrees());
        return stance.withSweep(endSweepDegrees + swingSign * driftDegrees);
    }

    /**
     * 两个起势 / 落点之间平滑过渡，两端速度为零。
     *
     * @param tiltShare 倾角与前倾在前多少进度内转完（0～1]；小于 1 时先翻平面再转刃
     */
    private static SwingFrame reposition(SwingFrame from, SwingFrame to, float progress, float tiltShare) {
        float bodyAmount = smooth(progress);
        float planeAmount = smooth(progress / tiltShare);
        return new SwingFrame(
                lerp(from.pivotRight(), to.pivotRight(), bodyAmount),
                lerp(from.pivotUp(), to.pivotUp(), bodyAmount),
                lerp(from.pivotForward(), to.pivotForward(), bodyAmount),
                lerp(from.tiltDegrees(), to.tiltDegrees(), planeAmount),
                lerp(from.leanDegrees(), to.leanDegrees(), planeAmount),
                lerp(from.sweepDegrees(), to.sweepDegrees(), bodyAmount));
    }

    /**
     * 爆发曲线：前半段 sharpness 次方加速，后半段三次减速并可略微越过终点再收回。
     * 两段在中点速度连续，中点峰速 = 平均速度 × sharpness；sharpness 超过 3 的部分转成过冲。
     */
    private static float strikeCurve(float value, float sharpness) {
        float fraction = Mth.clamp(value, 0f, 1f);
        if (fraction < 0.5f) {
            return 0.5f * (float) Math.pow(2f * fraction, sharpness);
        }
        float overshoot = sharpness - 3f;
        float remaining = 2f * fraction - 2f;
        float settle = 1f + (overshoot + 1f) * remaining * remaining * remaining + overshoot * remaining * remaining;
        return 0.5f + 0.5f * settle;
    }

    // ---------------------------------------------------------------- 斩击平面 → 剑姿

    /**
     * 斩击平面里的一帧。
     *
     * @param pivotRight   支点相对腰部向右（方块）
     * @param pivotUp      支点相对腰部向上（方块）
     * @param pivotForward 支点相对腰部向前（方块）
     * @param tiltDegrees  平面绕前方轴的倾角；正值右侧抬高
     * @param leanDegrees  平面前倾；正值正前方的刃往下压
     * @param sweepDegrees 刃在平面内的转角；0 = 正前方，正值转向平面右侧轴
     */
    private record SwingFrame(float pivotRight, float pivotUp, float pivotForward,
                              float tiltDegrees, float leanDegrees, float sweepDegrees) {
        SwingFrame withSweep(float sweep) {
            return new SwingFrame(pivotRight, pivotUp, pivotForward, tiltDegrees, leanDegrees, sweep);
        }

        SwingFrame withTilt(float tilt) {
            return new SwingFrame(pivotRight, pivotUp, pivotForward, tilt, leanDegrees, sweepDegrees);
        }

        SwingFrame raisedBy(float upBlocks) {
            return new SwingFrame(pivotRight, pivotUp + upBlocks, pivotForward, tiltDegrees, leanDegrees, sweepDegrees);
        }
    }

    /**
     * 把斩击平面里的刃方向换成渲染器用的剑柄位置与偏航 / 俯仰 / 翻滚。
     * 渲染器按 rotateY(-yaw) · rotateX(90°-pitch) · rotateY(roll) 摆模型（模型 +Y 为刃轴、+Z 为刃面法线），
     * 这里反推出 roll，让刃面法线等于斩击平面法线，刃口始终领先，刃竖直朝上时也不会翻面。
     */
    private static FloatingCarianSwordPose arcPose(SwingFrame frame, float hiltRadiusBlocks, float scale,
                                                   boolean trailing) {
        double tilt = Math.toRadians(frame.tiltDegrees());
        double lean = Math.toRadians(frame.leanDegrees());
        double sweep = Math.toRadians(frame.sweepDegrees());
        // 平面侧轴：施法者右方绕前方轴转 tilt。分量顺序（右, 上, 前）。
        double sideRight = Math.cos(tilt);
        double sideUp = Math.sin(tilt);
        // 平面前轴：正前方下压 lean，再对侧轴正交化。
        double frontUp = -Math.sin(lean);
        double frontForward = Math.cos(lean);
        double frontAlongSide = frontUp * sideUp;
        double frontRight = -frontAlongSide * sideRight;
        frontUp -= frontAlongSide * sideUp;
        double frontLength = Math.sqrt(frontRight * frontRight + frontUp * frontUp + frontForward * frontForward);
        frontRight /= frontLength;
        frontUp /= frontLength;
        frontForward /= frontLength;

        double bladeRight = Math.cos(sweep) * frontRight + Math.sin(sweep) * sideRight;
        double bladeUp = Math.cos(sweep) * frontUp + Math.sin(sweep) * sideUp;
        double bladeForward = Math.cos(sweep) * frontForward;
        // 平面法线 = 侧轴 × 前轴（侧轴前向分量为 0）。
        double normalRight = sideUp * frontForward;
        double normalUp = -sideRight * frontForward;
        double normalForward = sideRight * frontUp - sideUp * frontRight;

        double yaw = Math.atan2(bladeRight, bladeForward);
        double pitch = Math.asin(Mth.clamp(bladeUp, -1.0, 1.0));
        // 渲染器在 roll=0 时模型 +X、+Z 落到的方向，用来量出刃面法线需要的翻滚角。
        double edgeRight = -Math.cos(yaw);
        double edgeForward = Math.sin(yaw);
        double faceRight = Math.sin(pitch) * Math.sin(yaw);
        double faceUp = -Math.cos(pitch);
        double faceForward = Math.sin(pitch) * Math.cos(yaw);
        double roll = Math.atan2(
                normalRight * edgeRight + normalForward * edgeForward,
                normalRight * faceRight + normalUp * faceUp + normalForward * faceForward);

        return new FloatingCarianSwordPose(
                frame.pivotRight() + (float) (bladeRight * hiltRadiusBlocks),
                frame.pivotUp() + (float) (bladeUp * hiltRadiusBlocks),
                frame.pivotForward() + (float) (bladeForward * hiltRadiusBlocks),
                (float) Math.toDegrees(yaw),
                (float) Math.toDegrees(pitch),
                (float) Math.toDegrees(roll),
                scale,
                trailing);
    }

    private static float lerp(float from, float to, float amount) {
        return from + (to - from) * amount;
    }

    /** 两端速度为零，保持相邻段的衔接。 */
    private static float smooth(float value) {
        float fraction = Mth.clamp(value, 0f, 1f);
        return fraction * fraction * (3f - 2f * fraction);
    }
}
