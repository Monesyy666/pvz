package com.pvz.attack;

import com.pvz.config.GameConfig;
import com.pvz.core.GameManager;
import com.pvz.model.plant.Plant;

/**
 * 范围爆炸策略 —— 策略模式中的 ConcreteStrategy。
 *
 * 以植物所在格为中心，对 radius 半径内的所有僵尸造成范围伤害。
 */
public class ExplodeStrategy implements AttackStrategy {

    @Override
    public void attack(GameManager game, Plant host) {
        game.applyAreaDamage(host.getRow(), host.getCol(),
                GameConfig.CHERRYBOMB_DAMAGE, GameConfig.CHERRYBOMB_RADIUS);
    }

    @Override
    public String name() {
        return "范围爆炸";
    }
}
