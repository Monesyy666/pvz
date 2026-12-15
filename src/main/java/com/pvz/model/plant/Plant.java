package com.pvz.model.plant;

import com.pvz.attack.Weapon;
import com.pvz.config.GameConfig;
import com.pvz.core.GameManager;

/**
 * 植物基类 —— 桥梁模式中的 Abstraction（抽象化）。
 *
 * 持有 Weapon（Implementor）引用，通过组合把“植物种类”和“攻击方式”解耦：
 * 新增一种植物、或新增一种攻击方式，都不用改动对方。
 */
public abstract class Plant {

    protected final int row;
    protected final int col;
    protected final int cost;
    protected double hp;
    protected final double maxHp;
    protected Weapon weapon;          // 桥梁：实现化接口
    protected long lastAttackMs = 0;  // 上次攻击时间
    protected boolean alive = true;

    public Plant(int row, int col, int cost, double hp) {
        this.row = row;
        this.col = col;
        this.cost = cost;
        this.maxHp = hp;
        this.hp = hp;
    }

    /** 植物类型名（用于渲染与判断）。 */
    public abstract String getType();

    public int getRow() { return row; }
    public int getCol() { return col; }
    public int getCost() { return cost; }
    public double getHp() { return hp; }
    public double getMaxHp() { return maxHp; }
    public boolean isAlive() { return alive; }
    public Weapon getWeapon() { return weapon; }

    /** 中心点像素坐标。 */
    public double getX() { return col * GameConfig.CELL_WIDTH + GameConfig.CELL_WIDTH / 2.0; }
    public double getY() { return GameConfig.LAWN_TOP + row * GameConfig.CELL_HEIGHT + GameConfig.CELL_HEIGHT / 2.0; }

    /** 受到伤害（被僵尸啃食等）。 */
    public void takeDamage(double damage) {
        hp -= damage;
        if (hp <= 0) {
            hp = 0;
            alive = false;
        }
    }

    /**
     * 每帧更新：默认按武器冷却触发攻击。
     * 攻击细节完全委托给 Weapon，植物本身不关心“怎么攻击”。
     */
    public void update(GameManager game, long nowMs, long deltaMs) {
        if (!alive) {
            return;
        }
        if (weapon != null && nowMs - lastAttackMs >= weapon.getCooldownMs()) {
            weapon.attack(game, this);
            lastAttackMs = nowMs;
        }
    }
}
