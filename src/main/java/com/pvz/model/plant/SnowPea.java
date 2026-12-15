package com.pvz.model.plant;

import com.pvz.attack.PeaWeapon;
import com.pvz.attack.SingleShotStrategy;
import com.pvz.config.GameConfig;

/**
 * 寒冰射手：单体攻击 + 减速。
 *
 * 与豌豆射手是同一类植物，只是“攻击方式”不同（寒冰豌豆附带减速）。
 * 这正是桥梁模式的价值：植物维度不变，攻击维度独立变化。
 */
public class SnowPea extends Plant {

    public SnowPea(int row, int col) {
        super(row, col, GameConfig.SNOWPEA_COST, GameConfig.PLANT_HP);
        // 寒冰豌豆：单发直射、附带减速
        this.weapon = new PeaWeapon(new SingleShotStrategy(true));
    }

    @Override
    public String getType() {
        return "SnowPea";
    }
}
