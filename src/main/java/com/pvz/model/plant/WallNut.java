package com.pvz.model.plant;

import com.pvz.attack.NoWeapon;
import com.pvz.config.GameConfig;

/**
 * 坚果墙：纯防御，血量高，无攻击。
 */
public class WallNut extends Plant {

    public WallNut(int row, int col) {
        super(row, col, GameConfig.WALLNUT_COST, GameConfig.WALLNUT_HP);
        this.weapon = NoWeapon.INSTANCE;
    }

    @Override
    public String getType() {
        return "WallNut";
    }
}
