package com.eldenring.spells.spell.curve;

/**
 * 卡利亚迅剑服务端时间轴。与悬浮剑动画对齐：每刀 10 tick = 0.5 秒。
 * <p>
 * 命中窗、收招写死；伤害数字在 Spell / toml。
 */
public final class CarianSlicerCastCurve {

    /**
     * 单刀片长（tick）。调大 → 每刀更慢、连斩更疏；必须与输入计时一致。
     */
    public static final int SLASH_DURATION_TICKS = 10;

    /**
     * 本刀结算伤害与斩击音的 tick（从本刀第 0 tick 起算）。
     * 动作组 0～0.375 秒挥砍、0.375～0.5 秒收刀定格；4 落在挥砍中段。
     * 调小 → 出手更早结算，调大 → 更接近收招才打到人。
     */
    public static final int HIT_TICK = 4;

    /**
     * 收到停止请求后，最多再撑几 tick 让本刀命中窗跑完。
     * 略大于 {@link #SLASH_DURATION_TICKS}，避免 CancelCast 瞬间砍掉最后一刀伤害。
     */
    public static final int STOP_GRACE_TICKS = SLASH_DURATION_TICKS + 2;

    /**
     * 一次施法最多挥出的刀数。按住更久也不会超过这个数；松手仍会提前收剑。
     * 非玩家施法者没有松手，砍满这些刀后自行结束。
     */
    public static final int MAXIMUM_SLASH_COUNT = 10;

    private CarianSlicerCastCurve() {
    }

    /**
     * 实体存活总 tick 落在本刀的哪一帧（0 … {@link #SLASH_DURATION_TICKS}-1）。
     */
    public static int tickIntoCurrentSlash(int entityAgeTicks) {
        int safeAge = Math.max(0, entityAgeTicks);
        return safeAge % SLASH_DURATION_TICKS;
    }

    /**
     * 当前这一刀是否刚到命中帧（每刀只为 true 一次）。
     */
    public static boolean isHitTick(int entityAgeTicks) {
        return tickIntoCurrentSlash(entityAgeTicks) == HIT_TICK;
    }

    /**
     * 第几刀（从 0 起）。与客户端 {@code slashSequenceIndex} 对齐意图相同。
     */
    public static int slashSequenceIndex(int entityAgeTicks) {
        return Math.max(0, entityAgeTicks) / SLASH_DURATION_TICKS;
    }

    /**
     * 第 {@link #MAXIMUM_SLASH_COUNT} 刀已经播到本刀最后一帧，可以收剑，不会再开下一刀。
     */
    public static boolean hasFinishedSlashBudget(int entityAgeTicks) {
        int lastSlashIndex = MAXIMUM_SLASH_COUNT - 1;
        return slashSequenceIndex(entityAgeTicks) > lastSlashIndex
                || (slashSequenceIndex(entityAgeTicks) == lastSlashIndex
                && tickIntoCurrentSlash(entityAgeTicks) >= SLASH_DURATION_TICKS - 1);
    }
}
