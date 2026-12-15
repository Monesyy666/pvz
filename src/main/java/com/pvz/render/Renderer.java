package com.pvz.render;

import com.pvz.core.Projectile;
import com.pvz.core.Sun;
import com.pvz.model.plant.Plant;
import com.pvz.model.zombie.Zombie;

/**
 * 渲染接口 —— 适配器模式中的 Target（目标接口）。
 *
 * 游戏逻辑只依赖这个抽象接口，与具体 UI 框架（JavaFX）解耦（DIP）。
 */
public interface Renderer {

    void clear();

    void drawCell(int row, int col);

    void drawPlant(Plant plant);

    void drawZombie(Zombie zombie);

    void drawProjectile(Projectile projectile);

    void drawSun(Sun sun);
}
