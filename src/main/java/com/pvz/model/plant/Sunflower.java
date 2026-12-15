package com.pvz.model.plant;

import com.pvz.attack.NoWeapon;
import com.pvz.config.GameConfig;
import com.pvz.core.GameManager;
import com.pvz.core.Sun;

/**
 * 向日葵：生产阳光，无攻击能力。
 *
 * 覆写 update，用“生产阳光”替换父类的“攻击”节奏，体现子类可扩展父类行为（OCP）。
 */
public class Sunflower extends Plant {

    private long lastProduceMs = 0;

    public Sunflower(int row, int col) {
        super(row, col, GameConfig.SUNFLOWER_COST, GameConfig.PLANT_HP);
        this.weapon = NoWeapon.INSTANCE;
    }

    @Override
    public String getType() {
        return "Sunflower";
    }

    @Override
    public void update(GameManager game, long nowMs, long deltaMs) {
        if (!alive) {
            return;
        }
        // 每隔一段时间产出一颗可拾取的阳光
        if (nowMs - lastProduceMs >= GameConfig.SUNFLOWER_PRODUCE_INTERVAL_MS) {
            game.spawnSun(new Sun(getX(), getY() - 20, getY() - 20, GameConfig.SUN_VALUE));
            lastProduceMs = nowMs;
        }
    }
}
