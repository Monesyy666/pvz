package com.pvz.attack;

import com.pvz.core.GameManager;
import com.pvz.model.plant.Plant;

/**
 * 空武器（Null Object）—— 桥梁模式中的一种 Implementor。
 *
 * 向日葵、坚果墙没有攻击能力，用空对象代替 null，避免到处判空。
 */
public final class NoWeapon implements Weapon {

    public static final NoWeapon INSTANCE = new NoWeapon();

    private NoWeapon() {}

    @Override
    public long getCooldownMs() {
        return Long.MAX_VALUE; // 永不到达冷却，永不攻击
    }

    @Override
    public void attack(GameManager game, Plant host) {
        // 无攻击
    }

    @Override
    public String name() {
        return "无";
    }
}
