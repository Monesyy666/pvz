package com.pvz.render;

import com.pvz.config.GameConfig;
import com.pvz.core.Projectile;
import com.pvz.core.Sun;
import com.pvz.model.plant.CherryBomb;
import com.pvz.model.plant.Plant;
import com.pvz.model.zombie.BucketheadZombie;
import com.pvz.model.zombie.ConeheadZombie;
import com.pvz.model.zombie.Zombie;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

/**
 * JavaFX 渲染适配器 —— 适配器模式中的 Adapter。
 *
 * 把 JavaFX 的 GraphicsContext（Adaptee）适配成游戏所需的 Renderer（Target）接口，
 * 使游戏核心不依赖 JavaFX，将来换渲染引擎只需换一个适配器。
 *
 * 所有植物、僵尸、子弹、阳光和背景都来自 /images 下的美术资源：
 * GIF 由 {@link AssetManager} 逐帧解码，按游戏时间循环播放。
 */
public class JavaFXRendererAdapter implements Renderer {

    private final GraphicsContext g;
    private final AssetManager assets = AssetManager.get();

    public JavaFXRendererAdapter(GraphicsContext g) {
        this.g = g;
    }

    @Override
    public void clear() {
        g.setFill(Color.web("#3b6b2e"));
        g.fillRect(0, 0, GameConfig.SCENE_WIDTH, GameConfig.SCENE_HEIGHT);
        // 草坪背景（顶部 100px 是栅栏装饰，下方 500px 与 5×9 格子对齐）
        g.drawImage(assets.image("background.jpg"),
                0, 0, GameConfig.SCENE_WIDTH, GameConfig.SCENE_HEIGHT);
    }

    @Override
    public void drawCell(int row, int col) {
        double x = col * GameConfig.CELL_WIDTH;
        double y = GameConfig.LAWN_TOP + row * GameConfig.CELL_HEIGHT;
        // 只画一层很淡的格子线，方便判断可种植位置，不遮挡草坪美术
        g.setStroke(Color.rgb(0, 0, 0, 0.07));
        g.setLineWidth(1);
        g.strokeRect(x + 0.5, y + 0.5, GameConfig.CELL_WIDTH, GameConfig.CELL_HEIGHT);
    }

    @Override
    public void drawPlant(Plant plant) {
        long now = System.currentTimeMillis();
        double cx = plant.getX();
        double bottom = GameConfig.LAWN_TOP + (plant.getRow() + 1) * GameConfig.CELL_HEIGHT - 4;

        // 樱桃炸弹引信快燃尽时切换成爆炸动画
        if (plant instanceof CherryBomb bomb && bomb.getFuseProgress(now) > 0.55) {
            drawExplosion(now, cx, bottom);
        } else {
            Sprite sprite = assets.sprite(plantSprite(plant));
            double[] size = fit(sprite, 88, 84);
            double x = cx - size[0] / 2;
            double y = bottom - size[1];
            Image frame = sprite.frameAt(now);
            g.drawImage(frame, x, y, size[0], size[1]);
            drawPlantHealthBar(plant, cx, y - 8);
        }
    }

    private void drawExplosion(long now, double cx, double bottom) {
        Sprite boom = assets.sprite("plants/cherrybomb_boom.gif");
        double[] size = fit(boom, 170, 155);
        double x = cx - size[0] / 2;
        double y = bottom - size[1];
        g.drawImage(boom.frameAt(now), x, y, size[0], size[1]);
    }

    private void drawPlantHealthBar(Plant plant, double cx, double y) {
        if (plant.getHp() < plant.getMaxHp()) {
            drawBar(cx - 24, y, 48, plant.getHp() / plant.getMaxHp(), Color.RED);
        }
    }

    private String plantSprite(Plant plant) {
        return switch (plant.getType()) {
            case "Sunflower"  -> "plants/sunflower.gif";
            case "Peashooter" -> "plants/peashooter.gif";
            case "SnowPea"    -> "plants/snowpea.gif";
            case "WallNut"    -> wallnutSprite(plant);
            case "CherryBomb" -> "plants/cherrybomb.gif";
            default           -> "plants/peashooter.gif";
        };
    }

    /** 坚果墙按剩余血量切换完好/裂纹/严重裂纹三种外观。 */
    private String wallnutSprite(Plant plant) {
        double ratio = plant.getHp() / plant.getMaxHp();
        if (ratio < 0.34) {
            return "plants/wallnut_cracked2.gif";
        }
        if (ratio < 0.67) {
            return "plants/wallnut_cracked1.gif";
        }
        return "plants/wallnut.gif";
    }

    @Override
    public void drawZombie(Zombie zombie) {
        long now = System.currentTimeMillis();
        String kind = zombie instanceof BucketheadZombie ? "buckethead"
                : zombie instanceof ConeheadZombie ? "conehead"
                : "zombie";
        String state = zombie.isEating() ? "attack" : "walk";
        Sprite sprite = assets.sprite("zombies/" + kind + "_" + state + ".gif");

        double[] size = fit(sprite, 104, 96);
        double bottom = GameConfig.LAWN_TOP + (zombie.getRow() + 1) * GameConfig.CELL_HEIGHT - 4;
        // 僵尸 GIF 里人物偏画面右侧，这里让身体中心与逻辑坐标 x 对齐
        double x = zombie.getX() - size[0] * 0.62;
        double y = bottom - size[1];
        Image frame = sprite.frameAt(now);
        g.drawImage(frame, x, y, size[0], size[1]);

        // 被寒冰减速时叠加一层淡蓝色
        if (zombie.isSlowed()) {
            g.setGlobalAlpha(0.22);
            g.setFill(Color.web("#7fd8ff"));
            g.fillRect(x + size[0] * 0.18, y + size[1] * 0.08, size[0] * 0.68, size[1] * 0.88);
            g.setGlobalAlpha(1);
        }

        double barX = zombie.getX() - 22;
        double barY = y - 9;
        if (zombie.getArmor() < zombie.getMaxArmor() && zombie.getMaxArmor() > 0) {
            drawBar(barX, barY - 8, 44, zombie.getArmor() / zombie.getMaxArmor(), Color.GRAY);
        }
        if (zombie.getHealth() < zombie.getMaxHealth()) {
            drawBar(barX, barY, 44, zombie.getHealth() / zombie.getMaxHealth(), Color.RED);
        }
    }

    @Override
    public void drawProjectile(Projectile projectile) {
        Sprite sprite = assets.sprite(projectile.isSlowing()
                ? "bullets/pea_ice.png" : "bullets/pea_normal.png");
        double[] size = fit(sprite, 30, 24);
        double x = projectile.getX() - size[0] / 2;
        double y = projectile.getY() - size[1] / 2;
        g.drawImage(sprite.frameAt(System.currentTimeMillis()), x, y, size[0], size[1]);
    }

    @Override
    public void drawSun(Sun sun) {
        Sprite sprite = assets.sprite("sun.gif");
        double size = 48;
        double x = sun.getX() - size / 2;
        double y = sun.getY() - size / 2;
        g.drawImage(sprite.frameAt(System.currentTimeMillis()), x, y, size, size);
    }

    /** 在 maxW × maxH 的范围内等比缩放，返回 {宽, 高}。 */
    private static double[] fit(Sprite sprite, double maxW, double maxH) {
        double scale = Math.min(maxW / sprite.getWidth(), maxH / sprite.getHeight());
        return new double[]{sprite.getWidth() * scale, sprite.getHeight() * scale};
    }

    private void drawBar(double x, double y, double w, double ratio, Color color) {
        double r = Math.max(0, Math.min(1, ratio));
        g.setFill(Color.rgb(0, 0, 0, 0.55));
        g.fillRect(x - 1, y - 1, w + 2, 8);
        g.setFill(Color.DARKGRAY);
        g.fillRect(x, y, w, 6);
        g.setFill(color);
        g.fillRect(x, y, w * r, 6);
    }
}
