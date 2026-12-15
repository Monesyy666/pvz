package com.pvz.attack;

import com.pvz.core.GameManager;
import com.pvz.model.plant.Plant;

/**
 * 武器接口 —— 桥梁模式中的 Implementor（实现化）。
 *
 * “植物种类”（Abstraction）与“攻击方式”（Weapon 实现类）两个维度各自独立，
 * 通过组合而非继承来连接，新增攻击方式无需改动植物类。
 */
public interface Weapon {

    /** 攻击冷却时间（毫秒），由植物判断是否到了可攻击时机。 */
    long getCooldownMs();

    /** 执行攻击，具体如何攻击委托给攻击策略（策略模式）。 */
    void attack(GameManager game, Plant host);

    /** 武器名称，用于日志/展示。 */
    String name();
}
