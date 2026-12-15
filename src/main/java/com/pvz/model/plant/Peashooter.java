package com.pvz.model.plant;

import com.pvz.attack.PeaWeapon;
import com.pvz.attack.SingleShotStrategy;
import com.pvz.config.GameConfig;

/**
 * 豌豆射手：单体攻击。
 *
 * 桥梁模式 RefinedAbstraction：同是“射击类植物”，通过组合 PeaWeapon 决定其攻击方式。
 */
public class Peashooter extends Plant {

    public Peashooter(int row, int col) {
        super(row, col, GameConfig.PEASHOOTER_COST, GameConfig.PLANT_HP);
        // 普通豌豆：单发直射、不减速
        this.weapon = new PeaWeapon(new SingleShotStrategy(false));
    }

    @Override
    public String getType() {
        return "Peashooter";
    }
}
