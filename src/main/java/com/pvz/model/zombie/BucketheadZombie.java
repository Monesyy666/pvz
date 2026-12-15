package com.pvz.model.zombie;

import com.pvz.config.GameConfig;

/**
 * 铁桶僵尸 —— 装饰者模式中的 ConcreteDecorator。
 *
 * 与路障僵尸同构，只是护甲更厚。体现装饰者的“可叠加、可组合”：
 * 同一套装饰逻辑换不同的护甲数值即可产生新僵尸类型（OCP）。
 */
public class BucketheadZombie extends ZombieDecorator {

    private double armor;
    private final double maxArmor;

    public BucketheadZombie(Zombie inner) {
        super(inner);
        this.maxArmor = GameConfig.BUCKET_ARMOR;
        this.armor = maxArmor;
    }

    @Override public double getArmor() { return armor + inner.getArmor(); }
    @Override public double getMaxArmor() { return maxArmor + inner.getMaxArmor(); }

    @Override
    public double absorbArmor(double damage) {
        if (armor >= damage) {
            armor -= damage;
            return 0;
        }
        double rest = damage - armor;
        armor = 0;
        return inner.absorbArmor(rest);
    }

    @Override public String getDisplayName() { return "铁桶僵尸"; }

    @Override public int scoreValue() { return GameConfig.BUCKET_ZOMBIE_SCORE; }
}
