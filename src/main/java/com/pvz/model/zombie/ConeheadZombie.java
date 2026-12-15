package com.pvz.model.zombie;

import com.pvz.config.GameConfig;

/**
 * 路障僵尸 —— 装饰者模式中的 ConcreteDecorator。
 *
 * 在普通僵尸基础上叠加“路障护甲”。护甲先于生命受到伤害，护甲打穿后再伤及生命。
 * 相当于 `new ConeheadZombie(new NormalZombie(row, x))` 这种叠加写法。
 */
public class ConeheadZombie extends ZombieDecorator {

    private double armor;
    private final double maxArmor;

    public ConeheadZombie(Zombie inner) {
        super(inner);
        this.maxArmor = GameConfig.CONE_ARMOR;
        this.armor = maxArmor;
    }

    @Override public double getArmor() { return armor + inner.getArmor(); }
    @Override public double getMaxArmor() { return maxArmor + inner.getMaxArmor(); }

    @Override
    public double absorbArmor(double damage) {
        if (armor >= damage) {
            armor -= damage;         // 本层护甲完全吸收
            return 0;
        }
        double rest = damage - armor; // 本层护甲耗尽
        armor = 0;
        return inner.absorbArmor(rest); // 剩余伤害转发给内层（正确转发）
    }

    @Override public String getDisplayName() { return "路障僵尸"; }

    @Override public int scoreValue() { return GameConfig.CONE_ZOMBIE_SCORE; }
}
