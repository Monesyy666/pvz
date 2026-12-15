package com.pvz.attack;

import com.pvz.core.GameManager;
import com.pvz.model.plant.Plant;

/**
 * 爆炸类武器 —— 桥梁模式中的 ConcreteImplementor（一次性）。
 *
 * 注意：樱桃炸弹是一次性爆炸，不同于持续射击类武器。
 * 它不遵循“每隔冷却就射击”的节奏，而是由 CherryBomb 自己计时后触发一次
 * —— 这正是里氏替换原则(LSP)的教学点：不要强行把“一次性爆炸”塞进“持续射击”接口。
 */
public class BombWeapon implements Weapon {

    private final AttackStrategy strategy = new ExplodeStrategy();

    @Override
    public long getCooldownMs() {
        return Long.MAX_VALUE; // 由 CherryBomb 自己计时触发，不依赖冷却
    }

    @Override
    public void attack(GameManager game, Plant host) {
        strategy.attack(game, host);
    }

    @Override
    public String name() {
        return "爆炸";
    }
}
