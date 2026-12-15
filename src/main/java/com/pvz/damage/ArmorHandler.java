package com.pvz.damage;

/**
 * 护甲处理者 —— 责任链第二环。
 *
 * 先让目标僵尸的护甲吸收伤害，得到穿透护甲的剩余伤害后继续传递。
 * 护甲的“先护甲、后生命”顺序在僵尸装饰者里实现，这里只负责编排流程。
 */
public class ArmorHandler implements DamageHandler {

    private DamageHandler next;

    @Override
    public void setNext(DamageHandler next) {
        this.next = next;
    }

    @Override
    public void handle(DamageContext ctx) {
        ctx.amount = ctx.target.absorbArmor(ctx.amount);
        if (next != null) {
            next.handle(ctx);
        }
    }
}
