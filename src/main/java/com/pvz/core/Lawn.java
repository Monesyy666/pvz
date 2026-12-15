package com.pvz.core;

import com.pvz.config.GameConfig;
import com.pvz.model.plant.Plant;

/**
 * 草坪（5×9 网格），负责植物的占用关系。
 *
 * 职责单一：只管理“哪一格种了哪株植物”，不关心攻击、移动等其它逻辑。
 */
public class Lawn {

    private final Plant[][] cells = new Plant[GameConfig.ROWS][GameConfig.COLS];

    /** 该格是否可种植物。 */
    public boolean canPlant(int row, int col) {
        return row >= 0 && row < GameConfig.ROWS
                && col >= 0 && col < GameConfig.COLS
                && cells[row][col] == null;
    }

    /** 在指定格种下植物，返回是否成功。 */
    public boolean placePlant(int row, int col, Plant plant) {
        if (!canPlant(row, col)) {
            return false;
        }
        cells[row][col] = plant;
        return true;
    }

    /** 移除指定格的植物（植物死亡或爆炸后调用）。 */
    public void removePlant(int row, int col) {
        if (row >= 0 && row < GameConfig.ROWS && col >= 0 && col < GameConfig.COLS) {
            cells[row][col] = null;
        }
    }

    /** 获取指定格的植物，越界或空格返回 null。 */
    public Plant getPlant(int row, int col) {
        if (row < 0 || row >= GameConfig.ROWS || col < 0 || col >= GameConfig.COLS) {
            return null;
        }
        return cells[row][col];
    }
}
