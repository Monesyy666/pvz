package com.pvz.factory;

import com.pvz.model.zombie.Zombie;

/**
 * 僵尸工厂 —— 工厂方法模式中的抽象工厂（Creator）。
 *
 * 声明工厂方法 createZombie，把“具体生成哪种僵尸”延迟到子类决定。
 */
public abstract class ZombieFactory {

    /** 工厂方法：由具体子类实现，返回一个 Zombie。 */
    public abstract Zombie createZombie(int row, double x);
}
