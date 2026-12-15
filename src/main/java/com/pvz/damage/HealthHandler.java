package com.pvz.damage;

/**
 * 生命处理者 —— 责任链最后一环。
 *
 * 用穿透护甲后的剩余伤害扣减基础生命，结束责任链。
 */
public class HealthHandler implements DamageHandler {

    private DamageHandler next;

    @Override
    public void setNext(DamageHandler next) {
        this.next = next;
    }

    @Override
    public void handle(DamageContext ctx) {
        ctx.target.takeHealthDamage(ctx.amount);
        if (next != null) {
            next.handle(ctx);
        }
    }
}
