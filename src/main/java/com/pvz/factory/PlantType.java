package com.pvz.factory;

import com.pvz.config.GameConfig;

/**
 * 可种植的植物种类（含中文名与阳光价格）。
 *
 * 把植物的“显示名”和“价格”绑定在类型上，UI 直接取用，避免散落在各处（DRY）。
 */
public enum PlantType {
    SUNFLOWER("向日葵", GameConfig.SUNFLOWER_COST),
    PEASHOOTER("豌豆", GameConfig.PEASHOOTER_COST),
    SNOWPEA("寒冰", GameConfig.SNOWPEA_COST),
    WALLNUT("坚果", GameConfig.WALLNUT_COST),
    CHERRYBOMB("樱桃", GameConfig.CHERRYBOMB_COST);

    private final String label;
    private final int cost;

    PlantType(String label, int cost) {
        this.label = label;
        this.cost = cost;
    }

    public String label() { return label; }
    public int cost() { return cost; }
}
