package com.pvz.factory;

import com.pvz.model.zombie.ConeheadZombie;
import com.pvz.model.zombie.NormalZombie;
import com.pvz.model.zombie.Zombie;

/** 工厂方法模式：具体工厂，生产路障僵尸（普通僵尸 + 路障护甲）。 */
public class ConeheadZombieFactory extends ZombieFactory {

    @Override
    public Zombie createZombie(int row, double x) {
        return new ConeheadZombie(new NormalZombie(row, x));
    }
}
