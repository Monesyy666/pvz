package com.pvz.core;

import com.pvz.config.GameConfig;

/**
 * 阳光（可拾取的资源）。
 *
 * 天空掉落 / 向日葵产出的阳光都是该类实例，玩家点击后收集。
 */
public class Sun {

    private final double x;
    private double y;
    private final double targetY;
    private final int value;
    private boolean collected = false;

    public Sun(double x, double y, double targetY, int value) {
        this.x = x;
        this.y = y;
        this.targetY = targetY;
        this.value = value;
    }

    /** 每帧下落，直到到达目标高度。 */
    public void update(long deltaMs) {
        if (y < targetY) {
            y = Math.min(targetY, y + GameConfig.SUN_FALL_SPEED * deltaMs / 1000.0);
        }
    }

    /** 判断点击点是否落在阳光上。 */
    public boolean contains(double px, double py) {
        double r = 20;
        return Math.hypot(px - x, py - y) <= r;
    }

    public boolean isCollected() { return collected; }
    public void collect() { this.collected = true; }
    public int getValue() { return value; }
    public double getX() { return x; }
    public double getY() { return y; }
}
