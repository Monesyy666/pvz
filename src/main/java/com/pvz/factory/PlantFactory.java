package com.pvz.factory;

import com.pvz.model.plant.CherryBomb;
import com.pvz.model.plant.Peashooter;
import com.pvz.model.plant.Plant;
import com.pvz.model.plant.SnowPea;
import com.pvz.model.plant.Sunflower;
import com.pvz.model.plant.WallNut;

/**
 * 植物工厂 —— 简单工厂模式。
 *
 * 调用者只需给出植物类型，工厂负责 new 出对应的具体植物。
 * 把“创建哪个植物”的判定集中在一处，新增植物只需加一个分支（OCP）。
 */
public final class PlantFactory {

    private PlantFactory() {}

    public static Plant createPlant(PlantType type, int row, int col) {
        return switch (type) {
            case SUNFLOWER  -> new Sunflower(row, col);
            case PEASHOOTER -> new Peashooter(row, col);
            case SNOWPEA    -> new SnowPea(row, col);
            case WALLNUT    -> new WallNut(row, col);
            case CHERRYBOMB -> new CherryBomb(row, col);
        };
    }
}
