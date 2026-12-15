package com.pvz.core;

import com.pvz.config.GameConfig;

/**
 * 子弹（豌豆）。
 *
 * 由射击类植物产生，沿本行向右飞行，命中僵尸后消失。
 */
public class Projectile {

    private final int row;
    private double x;
    private final double y;
    private final int damage;
    private final boolean slowing;   // 是否附带减速（寒冰豌豆）
    private boolean alive = true;

    public Projectile(int row, double x, double y, int damage, boolean slowing) {
        this.row = row;
        this.x = x;
        this.y = y;
        this.damage = damage;
        this.slowing = slowing;
    }

    /** 向右飞行，飞出屏幕则失效。 */
    public void update(long deltaMs) {
        x += GameConfig.PEA_SPEED * deltaMs / 1000.0;
        if (x > GameConfig.SCENE_WIDTH) {
            alive = false;
        }
    }

    public int getRow() { return row; }
    public double getX() { return x; }
    public double getY() { return y; }
    public int getDamage() { return damage; }
    public boolean isSlowing() { return slowing; }
    public boolean isAlive() { return alive; }
    public void hit() { alive = false; }
}
