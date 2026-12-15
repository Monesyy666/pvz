package com.pvz.damage;

import com.pvz.config.GameConfig;

/**
 * 减速处理者 —— 责任链第一环。
 *
 * 若伤害附带减速效果（寒冰豌豆），则给目标施加减速，然后继续传递。
 */
public class SlowHandler implements DamageHandler {

    private DamageHandler next;

    @Override
    public void setNext(DamageHandler next) {
        this.next = next;
    }

    @Override
    public void handle(DamageContext ctx) {
        if (ctx.slowing) {
            ctx.target.applySlow(GameConfig.SLOW_DURATION_MS);
            ctx.slowApplied = true;
        }
        if (next != null) {
            next.handle(ctx);
        }
    }
}
