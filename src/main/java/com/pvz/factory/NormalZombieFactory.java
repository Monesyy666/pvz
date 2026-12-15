package com.pvz.factory;

import com.pvz.model.zombie.NormalZombie;
import com.pvz.model.zombie.Zombie;

/** 工厂方法模式：具体工厂，生产普通僵尸。 */
public class NormalZombieFactory extends ZombieFactory {

    @Override
    public Zombie createZombie(int row, double x) {
        return new NormalZombie(row, x);
    }
}
