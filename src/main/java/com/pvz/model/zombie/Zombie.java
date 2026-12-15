package com.pvz.model.zombie;

import com.pvz.config.GameConfig;
import com.pvz.core.GameManager;
import com.pvz.model.plant.Plant;

/**
 * 僵尸抽象组件 —— 装饰者模式中的 Component。
 *
 * 游戏逻辑一律面向 Zombie 抽象编程，无论是普通僵尸还是“穿了护甲”的装饰僵尸，
 * 对游戏来说都是同一类型。状态由具体组件 NormalZombie 维护，装饰者负责转发。
 */
public abstract class Zombie {

    // ===== 位置 / 状态 =====
    public abstract double getX();
    public abstract void setX(double x);
    public abstract int getRow();

    // ===== 属性 =====
    public abstract double getSpeed();          // 基础速度（像素/秒）
    public abstract double getHealth();         // 当前基础生命
    public abstract double getMaxHealth();
    public abstract double getArmor();          // 当前护甲（普通僵尸为 0）
    public abstract double getMaxArmor();

    // ===== 减速 =====
    public abstract boolean isSlowed();
    public abstract void applySlow(int ms);

    // ===== 受击 =====
    /** 护甲先吸收伤害，返回“穿透护甲的剩余伤害”。 */
    public abstract double absorbArmor(double damage);
    /** 直接扣减基础生命。 */
    public abstract void takeHealthDamage(double damage);

    // ===== 行为 =====
    public abstract boolean isDead();
    public abstract boolean isEating();
    public abstract void setEatingTarget(Plant plant);
    public abstract Plant getEatingTarget();
    public abstract String getDisplayName();
    /** 击杀该僵尸获得的分数。 */
    public abstract int scoreValue();
    public abstract void update(GameManager game, long nowMs, long deltaMs);

    /** 当前实际速度（受减速影响）。 */
    public double effectiveSpeed() {
        return isSlowed() ? getSpeed() * GameConfig.SLOW_FACTOR : getSpeed();
    }
}
