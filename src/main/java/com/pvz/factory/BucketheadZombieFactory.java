package com.pvz.factory;

import com.pvz.model.zombie.BucketheadZombie;
import com.pvz.model.zombie.NormalZombie;
import com.pvz.model.zombie.Zombie;

/** 工厂方法模式：具体工厂，生产铁桶僵尸（普通僵尸 + 铁桶护甲）。 */
public class BucketheadZombieFactory extends ZombieFactory {

    @Override
    public Zombie createZombie(int row, double x) {
        return new BucketheadZombie(new NormalZombie(row, x));
    }
}
