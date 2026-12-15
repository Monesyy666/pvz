package com.pvz.attack;

import com.pvz.core.GameManager;
import com.pvz.model.plant.Plant;

/**
 * 攻击策略接口 —— 策略模式 Strategy。
 *
 * 把“如何攻击”这个算法族抽象出来，武器(Weapon)作为 Context 持有它，
 * 运行时可以替换不同的攻击策略（单发直射 / 范围爆炸 …），
 * 而无需修改武器的其它逻辑。
 */
public interface AttackStrategy {

    /** 执行一次攻击。 */
    void attack(GameManager game, Plant host);

    /** 策略名称。 */
    String name();
}
