package com.pvz.render;

import javafx.scene.image.Image;

/**
 * 一段可循环播放的序列帧动画（由 GIF 逐帧解码而来，也可以是一张静态图）。
 *
 * 渲染器只把 {@link #frameAt(long)} 返回的当前帧画到画布上，
 * 动画播放完全由游戏循环的时间驱动，不依赖具体 UI 控件的计时。
 */
public final class Sprite {

    private final Image[] frames;
    private final long[] delaysMs;
    private final long totalMs;
    private final double width;
    private final double height;

    public Sprite(Image[] frames, long[] delaysMs) {
        if (frames.length == 0) {
            throw new IllegalArgumentException("Sprite 至少需要一帧");
        }
        this.frames = frames;
        this.delaysMs = delaysMs;
        long total = 0;
        for (long d : delaysMs) {
            total += Math.max(1, d);
        }
        this.totalMs = total;
        this.width = frames[0].getWidth();
        this.height = frames[0].getHeight();
    }

    public static Sprite single(Image image) {
        return new Sprite(new Image[]{image}, new long[]{Long.MAX_VALUE / 4});
    }

    /** 按时间取当前应显示的帧（循环播放）。 */
    public Image frameAt(long nowMs) {
        long t = Math.floorMod(nowMs, totalMs);
        for (int i = 0; i < frames.length; i++) {
            long d = Math.max(1, delaysMs[i]);
            if (t < d) {
                return frames[i];
            }
            t -= d;
        }
        return frames[frames.length - 1];
    }

    public double getWidth() { return width; }
    public double getHeight() { return height; }
}
