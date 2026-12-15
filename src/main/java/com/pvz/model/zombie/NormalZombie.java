package com.pvz.model.zombie;

import com.pvz.config.GameConfig;
import com.pvz.core.GameManager;
import com.pvz.model.plant.Plant;

/**
 * 普通僵尸 —— 装饰者模式中的 ConcreteComponent（具体组件）。
 *
 * 它是唯一持有真实状态的类：位置、生命、速度、减速、啃食目标都放在这里。
 * 装饰者（路障/铁桶）只在其基础上叠加护甲。
 */
public class NormalZombie extends Zombie {

    private final int row;
    private double x;
    private double hp;
    private final double maxHp;
    private final double speed;

    private boolean slowed = false;
    private long slowUntilMs = 0;
    private Plant eatingTarget = null;
    private boolean dead = false;

    public NormalZombie(int row, double x) {
        this.row = row;
        this.x = x;
        this.maxHp = GameConfig.NORMAL_ZOMBIE_HP;
        this.hp = maxHp;
        this.speed = GameConfig.ZOMBIE_SPEED;
    }

    @Override public double getX() { return x; }
    @Override public void setX(double x) { this.x = x; }
    @Override public int getRow() { return row; }
    @Override public double getSpeed() { return speed; }
    @Override public double getHealth() { return hp; }
    @Override public double getMaxHealth() { return maxHp; }
    @Override public double getArmor() { return 0; }  // 普通僵尸无护甲
    @Override public double getMaxArmor() { return 0; }

    @Override public boolean isSlowed() {
        return slowed && System.currentTimeMillis() < slowUntilMs;
    }

    @Override public void applySlow(int ms) {
        slowed = true;
        slowUntilMs = Math.max(slowUntilMs, System.currentTimeMillis() + ms);
    }

    @Override public double absorbArmor(double damage) {
        return damage; // 无护甲，伤害全部穿透
    }

    @Override public void takeHealthDamage(double damage) {
        hp -= damage;
        if (hp <= 0) {
            hp = 0;
            dead = true;
        }
    }

    @Override public boolean isDead() { return dead; }
    @Override public boolean isEating() { return eatingTarget != null && eatingTarget.isAlive(); }
    @Override public void setEatingTarget(Plant plant) { this.eatingTarget = plant; }
    @Override public Plant getEatingTarget() { return eatingTarget; }
    @Override public String getDisplayName() { return "普通僵尸"; }

    @Override public int scoreValue() { return GameConfig.NORMAL_ZOMBIE_SCORE; }

    @Override
    public void update(GameManager game, long nowMs, long deltaMs) {
        double dt = deltaMs / 1000.0;
        Plant target = eatingTarget;
        if (target != null && target.isAlive()) {
            // 正在啃食植物
            target.takeDamage(GameConfig.ZOMBIE_EAT_DPS * dt);
        } else {
            // 向左移动
            x -= effectiveSpeed() * dt;
            if (x <= 0) {
                x = 0;
                game.onZombieReachedHouse();
            }
        }
    }
}
