package com.pvz.attack;

import com.pvz.config.GameConfig;
import com.pvz.core.GameManager;
import com.pvz.model.plant.Plant;

/**
 * 豌豆类武器 —— 桥梁模式中的 ConcreteImplementor，同时是策略模式的 Context。
 *
 * 它本身只负责“何时能攻击”（冷却），真正“怎么攻击”委托给 AttackStrategy。
 * 同一种豌豆武器，换一个策略即可从普通射击变成寒冰射击。
 */
public class PeaWeapon implements Weapon {

    private AttackStrategy strategy; // 策略模式：可替换的攻击算法

    public PeaWeapon(AttackStrategy strategy) {
        this.strategy = strategy;
    }

    /** 运行时替换攻击策略（策略模式要点）。 */
    public void setStrategy(AttackStrategy strategy) {
        this.strategy = strategy;
    }

    @Override
    public long getCooldownMs() {
        return GameConfig.PEA_COOLDOWN_MS;
    }

    @Override
    public void attack(GameManager game, Plant host) {
        strategy.attack(game, host);
    }

    @Override
    public String name() {
        return strategy.name();
    }
}
