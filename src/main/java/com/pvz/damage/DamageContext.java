package com.pvz.damage;

import com.pvz.model.zombie.Zombie;

/**
 * 伤害上下文 —— 责任链中传递的“请求”对象。
 *
 * 携带目标僵尸、伤害数值、是否附带减速等信息，沿责任链逐级处理。
 */
public class DamageContext {

    public final Zombie target;
    public double amount;         // 剩余伤害（护甲处理后递减）
    public final boolean slowing; // 是否附带减速
    public boolean slowApplied = false;

    public DamageContext(Zombie target, double amount, boolean slowing) {
        this.target = target;
        this.amount = amount;
        this.slowing = slowing;
    }
}
