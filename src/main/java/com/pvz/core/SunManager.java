package com.pvz.core;

import com.pvz.config.GameConfig;

/**
 * 阳光资源管理器 —— 单例模式。
 *
 * 整个游戏只有一个阳光账户，负责“加阳光 / 扣阳光 / 判断能否支付”。
 */
public class SunManager {

    private static final SunManager INSTANCE = new SunManager();

    private int sun = GameConfig.INITIAL_SUN;

    private SunManager() {} // 私有构造：防止外部 new

    /** 单例访问点。 */
    public static SunManager getInstance() {
        return INSTANCE;
    }

    public int getSun() {
        return sun;
    }

    public boolean canAfford(int cost) {
        return sun >= cost;
    }

    /** 扣除阳光，余额不足返回 false。 */
    public boolean spend(int cost) {
        if (sun < cost) {
            return false;
        }
        sun -= cost;
        return true;
    }

    public void add(int amount) {
        sun += amount;
    }

    /** 重新开始时恢复初始阳光。 */
    public void reset() {
        sun = GameConfig.INITIAL_SUN;
    }
}
