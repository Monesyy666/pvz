package com.pvz.model.zombie;

import com.pvz.core.GameManager;
import com.pvz.model.plant.Plant;

/**
 * 僵尸装饰者 —— 装饰者模式中的 Decorator（抽象装饰者）。
 *
 * 持有一个被装饰的 Zombie（inner），默认把所有操作转发给它；
 * 具体装饰者只重写自己关心的部分（护甲）。护甲吸收逻辑保证“外层先吸收、再转发内层”。
 */
public abstract class ZombieDecorator extends Zombie {

    protected final Zombie inner;

    public ZombieDecorator(Zombie inner) {
        this.inner = inner;
    }

    // —— 默认转发给内层 ——
    @Override public double getX() { return inner.getX(); }
    @Override public void setX(double x) { inner.setX(x); }
    @Override public int getRow() { return inner.getRow(); }
    @Override public double getSpeed() { return inner.getSpeed(); }
    @Override public double getHealth() { return inner.getHealth(); }
    @Override public double getMaxHealth() { return inner.getMaxHealth(); }
    @Override public boolean isSlowed() { return inner.isSlowed(); }
    @Override public void applySlow(int ms) { inner.applySlow(ms); }
    @Override public boolean isDead() { return inner.isDead(); }
    @Override public boolean isEating() { return inner.isEating(); }
    @Override public void setEatingTarget(Plant plant) { inner.setEatingTarget(plant); }
    @Override public Plant getEatingTarget() { return inner.getEatingTarget(); }
    @Override public String getDisplayName() { return inner.getDisplayName(); }
    @Override public void update(GameManager game, long nowMs, long deltaMs) { inner.update(game, nowMs, deltaMs); }

    /** 生命伤害必须转发到内层（装饰者模式要点：正确转发 takeHealthDamage）。 */
    @Override public void takeHealthDamage(double damage) { inner.takeHealthDamage(damage); }

    // —— 护甲与分数交给具体装饰者实现 ——
    @Override public abstract double getArmor();
    @Override public abstract double getMaxArmor();
    @Override public abstract double absorbArmor(double damage);
    @Override public abstract int scoreValue();
}
