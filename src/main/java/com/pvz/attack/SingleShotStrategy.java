package com.pvz.attack;

import com.pvz.config.GameConfig;
import com.pvz.core.GameManager;
import com.pvz.core.Projectile;
import com.pvz.model.plant.Plant;

/**
 * 单发直射策略 —— 策略模式中的 ConcreteStrategy。
 *
 * 向本行右方发射一颗豌豆；构造时决定是否附带减速（寒冰豌豆）。
 */
public class SingleShotStrategy implements AttackStrategy {

    private final boolean slowing;

    public SingleShotStrategy(boolean slowing) {
        this.slowing = slowing;
    }

    @Override
    public void attack(GameManager game, Plant host) {
        double x = host.getX() + GameConfig.CELL_WIDTH / 2.0;
        double y = host.getY();
        Projectile pea = new Projectile(host.getRow(), x, y, GameConfig.PEA_DAMAGE, slowing);
        game.spawnProjectile(pea);
    }

    @Override
    public String name() {
        return slowing ? "寒冰豌豆" : "豌豆";
    }
}
