package com.pvz.model.plant;

import com.pvz.attack.BombWeapon;
import com.pvz.config.GameConfig;
import com.pvz.core.GameManager;

/**
 * 樱桃炸弹：一次性 3×3 范围爆炸。
 *
 * LSP（里氏替换原则）教学点：
 * 爆炸是一次性行为，它覆写 update，在引信燃尽后触发一次攻击并自我销毁，
 * 而不是复用“每隔冷却持续射击”的节奏 —— 不强行塞进持续射击接口。
 */
public class CherryBomb extends Plant {

    private long plantedMs = -1; // 种下时刻，-1 表示尚未开始计时

    public CherryBomb(int row, int col) {
        super(row, col, GameConfig.CHERRYBOMB_COST, GameConfig.CHERRYBOMB_HP);
        this.weapon = new BombWeapon();
    }

    @Override
    public String getType() {
        return "CherryBomb";
    }

    /** 引信燃烧进度（0~1），供渲染器切换爆炸动画。 */
    public double getFuseProgress(long nowMs) {
        if (plantedMs < 0) {
            return 0;
        }
        double progress = (nowMs - plantedMs) / (double) GameConfig.CHERRYBOMB_FUSE_MS;
        return Math.max(0, Math.min(1, progress));
    }

    @Override
    public void update(GameManager game, long nowMs, long deltaMs) {
        if (!alive) {
            return;
        }
        if (plantedMs < 0) {
            plantedMs = nowMs;
        }
        if (nowMs - plantedMs >= GameConfig.CHERRYBOMB_FUSE_MS) {
            weapon.attack(game, this); // 触发一次范围爆炸
            alive = false;             // 爆炸后自我销毁
        }
    }
}
